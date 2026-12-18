package com.corebanking.scheduling;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corebanking.accounts.AccountRepository;
import com.corebanking.auth.OwnershipService;
import com.corebanking.customers.Customer;
import com.corebanking.scheduling.dtos.CreateScheduledPaymentDto;
import com.corebanking.scheduling.dtos.ScheduledPaymentResponse;
import com.corebanking.shared.ForbiddenException;
import com.corebanking.shared.ResourceNotFoundException;
import com.corebanking.transactions.TransactionService;
import com.corebanking.transactions.TransactionStatus;
import com.corebanking.transactions.dtos.TransactionResponse;

@Service
public class ScheduledPaymentService {
    private static final ZoneOffset VIETNAM_OFFSET = ZoneOffset.ofHours(7);

    private final ScheduledPaymentRepository scheduledPaymentRepository;
    private final OwnershipService ownershipService;
    private final AccountRepository accountRepository;
    private final TransactionService transactionService;

    public ScheduledPaymentService(
            ScheduledPaymentRepository scheduledPaymentRepository,
            OwnershipService ownershipService,
            AccountRepository accountRepository,
            TransactionService transactionService) {
        this.scheduledPaymentRepository = scheduledPaymentRepository;
        this.ownershipService = ownershipService;
        this.accountRepository = accountRepository;
        this.transactionService = transactionService;
    }

    @Transactional
    public ScheduledPaymentResponse create(
            Authentication authentication,
            CreateScheduledPaymentDto dto) {
        Customer customer = ownershipService.getCurrentCustomer(authentication);
        _validateCron(dto.getCronExpression());

        if (dto.getSourceAccountId().equals(dto.getDestinationAccountId())) {
            throw new IllegalArgumentException(
                    "Source and destination accounts must be different");
        }

        accountRepository.findByIdAndCustomerId(dto.getSourceAccountId(), customer.getId())
                .orElseThrow(() -> new ForbiddenException(
                        "Source account does not belong to the current customer"));
        accountRepository.findById(dto.getDestinationAccountId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Destination account not found: " + dto.getDestinationAccountId()));

        Instant now = Instant.now();
        ScheduledPayment payment = ScheduledPayment.builder()
                .customerId(customer.getId())
                .sourceAccountId(dto.getSourceAccountId())
                .destinationAccountId(dto.getDestinationAccountId())
                .amount(dto.getAmount())
                .transactionFee(dto.getTransactionFee() == null
                        ? BigDecimal.ZERO
                        : dto.getTransactionFee())
                .transactionLocation(dto.getTransactionLocation())
                .cronExpression(dto.getCronExpression())
                .nextExecutionAt(_nextExecution(dto.getCronExpression(), now))
                .status(ScheduledPaymentStatus.ACTIVE)
                .createdAt(now)
                .updatedAt(now)
                .build();

        return _toResponse(scheduledPaymentRepository.save(payment));
    }

    public Page<ScheduledPaymentResponse> getCurrent(
            Authentication authentication,
            Pageable pageable) {
        Long customerId = ownershipService.getCurrentCustomer(authentication).getId();
        return scheduledPaymentRepository.findAllByCustomerId(customerId, pageable)
                .map(this::_toResponse);
    }

    public ScheduledPaymentResponse getCurrentById(
            Authentication authentication,
            Long id) {
        Long customerId = ownershipService.getCurrentCustomer(authentication).getId();
        return _toResponse(scheduledPaymentRepository.findByIdAndCustomerId(id, customerId)
                .orElseThrow(() -> new ForbiddenException(
                        "Scheduled payment does not belong to the current customer")));
    }

    @Transactional
    public ScheduledPaymentResponse pause(Authentication authentication, Long id) {
        ScheduledPayment payment = _findOwned(authentication, id);
        payment.setStatus(ScheduledPaymentStatus.PAUSED);
        payment.setUpdatedAt(Instant.now());
        return _toResponse(scheduledPaymentRepository.save(payment));
    }

    @Transactional
    public ScheduledPaymentResponse resume(Authentication authentication, Long id) {
        ScheduledPayment payment = _findOwned(authentication, id);
        if (payment.getStatus() == ScheduledPaymentStatus.CANCELLED) {
            throw new IllegalArgumentException("Cancelled scheduled payment cannot be resumed");
        }
        payment.setStatus(ScheduledPaymentStatus.ACTIVE);
        payment.setFailureReason(null);
        payment.setNextExecutionAt(_nextExecution(payment.getCronExpression(), Instant.now()));
        payment.setUpdatedAt(Instant.now());
        return _toResponse(scheduledPaymentRepository.save(payment));
    }

    @Transactional
    public ScheduledPaymentResponse cancel(Authentication authentication, Long id) {
        ScheduledPayment payment = _findOwned(authentication, id);
        payment.setStatus(ScheduledPaymentStatus.CANCELLED);
        payment.setNextExecutionAt(null);
        payment.setUpdatedAt(Instant.now());
        return _toResponse(scheduledPaymentRepository.save(payment));
    }

    @Transactional
    public void processDuePayments() {
        Instant now = Instant.now();
        List<ScheduledPayment> duePayments = scheduledPaymentRepository
                .findDuePayments(now, PageRequest.of(0, 100));

        for (ScheduledPayment duePayment : duePayments) {
            scheduledPaymentRepository.findByIdForUpdate(duePayment.getId())
                    .filter(payment -> payment.getStatus() == ScheduledPaymentStatus.ACTIVE)
                    .filter(payment -> payment.getNextExecutionAt() != null
                            && !payment.getNextExecutionAt().isAfter(now))
                    .ifPresent(this::_executeOnce);
        }
    }

    private void _executeOnce(ScheduledPayment payment) {
        Instant executionAt = payment.getNextExecutionAt();
        String idempotencyKey = "scheduled-payment:" + payment.getId() + ":" + executionAt;

        try {
            TransactionResponse result = transactionService.executeScheduledTransfer(
                    payment.getCustomerId(),
                    payment.getSourceAccountId(),
                    payment.getDestinationAccountId(),
                    payment.getAmount(),
                    payment.getTransactionFee(),
                    payment.getTransactionLocation(),
                    idempotencyKey);

            payment.setLastExecutedAt(Instant.now());
            if (result.status() == TransactionStatus.FAIL) {
                _markFailed(payment, result.failureReason());
                return;
            }

            payment.setNextExecutionAt(_nextExecution(payment.getCronExpression(), Instant.now()));
            payment.setUpdatedAt(Instant.now());
            scheduledPaymentRepository.save(payment);
        } catch (RuntimeException exception) {
            _markFailed(payment, exception.getMessage());
        }
    }

    private void _markFailed(ScheduledPayment payment, String reason) {
        payment.setStatus(ScheduledPaymentStatus.FAILED);
        payment.setFailureReason(reason == null ? "Scheduled transaction failed" : reason);
        payment.setNextExecutionAt(null);
        payment.setUpdatedAt(Instant.now());
        scheduledPaymentRepository.save(payment);
    }

    private ScheduledPayment _findOwned(Authentication authentication, Long id) {
        Long customerId = ownershipService.getCurrentCustomer(authentication).getId();
        return scheduledPaymentRepository.findByIdAndCustomerId(id, customerId)
                .orElseThrow(() -> new ForbiddenException(
                        "Scheduled payment does not belong to the current customer"));
    }

    private void _validateCron(String expression) {
        try {
            CronExpression.parse(expression);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Invalid cron expression. Spring cron uses 6 fields, for example: "
                            + "0 0 0 1 * *",
                    exception);
        }
    }

    private Instant _nextExecution(String expression, Instant from) {
        return CronExpression.parse(expression)
                .next(from.atZone(VIETNAM_OFFSET))
                .toInstant();
    }

    private ScheduledPaymentResponse _toResponse(ScheduledPayment payment) {
        return ScheduledPaymentResponse.builder()
                .id(payment.getId())
                .customerId(payment.getCustomerId())
                .sourceAccountId(payment.getSourceAccountId())
                .destinationAccountId(payment.getDestinationAccountId())
                .amount(payment.getAmount())
                .transactionFee(payment.getTransactionFee())
                .transactionLocation(payment.getTransactionLocation())
                .cronExpression(payment.getCronExpression())
                .nextExecutionAt(payment.getNextExecutionAt())
                .lastExecutedAt(payment.getLastExecutedAt())
                .status(payment.getStatus())
                .failureReason(payment.getFailureReason())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}
