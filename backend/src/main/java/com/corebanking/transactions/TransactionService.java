package com.corebanking.transactions;

import com.corebanking.accounts.Account;
import com.corebanking.accounts.AccountRepository;
import com.corebanking.accounts.AccountTier;
import com.corebanking.auth.OwnershipService;
import com.corebanking.customers.Customer;
import com.corebanking.customers.CustomerRepository;
import com.corebanking.shared.ForbiddenException;
import com.corebanking.shared.ConflictException;
import com.corebanking.transactions.dtos.CreateTransactionDto;
import com.corebanking.transactions.dtos.CreateDepositDto;
import com.corebanking.transactions.dtos.CreateTransferDto;
import com.corebanking.transactions.dtos.CreateWithdrawalDto;
import com.corebanking.transactions.dtos.TransactionResponse;
import com.corebanking.transactions.dtos.UpdateTransactionDto;
import com.corebanking.shared.ResourceNotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {
    private record DailyWindow(Instant from, Instant to) {
    }

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final OwnershipService ownershipService;
    private final TransactionLimitProperties transactionLimitProperties;
    private final CustomerRepository customerRepository;
    private final ApplicationEventPublisher eventPublisher;

    public TransactionService(
            TransactionRepository transactionRepository,
            AccountRepository accountRepository,
            OwnershipService ownershipService,
            TransactionLimitProperties transactionLimitProperties,
            CustomerRepository customerRepository,
            ApplicationEventPublisher eventPublisher) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.ownershipService = ownershipService;
        this.transactionLimitProperties = transactionLimitProperties;
        this.customerRepository = customerRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public TransactionResponse create(CreateTransactionDto dto) {
        _ensureIdempotencyKeyAvailable(dto.getIdempotencyKey());
        BigDecimal transactionFee = dto.getTransactionFee() == null
                ? BigDecimal.ZERO
                : dto.getTransactionFee();

        Account sourceAccount = null;
        Account destinationAccount = null;

        if (dto.getSourceAccountId() != null) {
            sourceAccount = _findAccountForUpdate(dto.getSourceAccountId());
        }

        if (dto.getDestinationAccountId() != null) {
            destinationAccount = _findAccountForUpdate(dto.getDestinationAccountId());
        }

        Account tierAccount = sourceAccount == null ? destinationAccount : sourceAccount;
        if (tierAccount == null) {
            throw new TransactionRejectedException(
                    "A transaction must have a source account or destination account");
        }

        Transaction transaction = Transaction.builder()
                .idempotencyKey(dto.getIdempotencyKey())
                .transactionType(dto.getTransactionType())
                .sourceAccountId(dto.getSourceAccountId())
                .destinationAccountId(dto.getDestinationAccountId())
                .amount(dto.getAmount())
                .transactionFee(transactionFee)
                .transactionLocation(dto.getTransactionLocation())
                .transactionTime(Instant.now())
                .tierAtTransaction(tierAccount.getTier())
                .status(TransactionStatus.SUCCESS)
                .build();

        _applyBalanceChanges(
                dto.getTransactionType(),
                sourceAccount,
                destinationAccount,
                dto.getAmount(),
                transactionFee);

        _refreshTier(sourceAccount);
        _refreshTier(destinationAccount);

        Account savedSourceAccount = sourceAccount == null
                ? null
                : accountRepository.save(sourceAccount);
        Account savedDestinationAccount = destinationAccount == null
                ? null
                : accountRepository.save(destinationAccount);

        Transaction savedTransaction = transactionRepository.save(transaction);

        eventPublisher.publishEvent(new TransactionCompletedEvent(savedTransaction.getId()));
        _refreshTier(savedSourceAccount);
        _refreshTier(savedDestinationAccount);

        return _toResponse(savedTransaction);
    }

    public TransactionResponse getById(Long id) {
        return _toResponse(_findEntity(id));
    }

    public Page<TransactionResponse> getBulk(Pageable pageable) {
        return getBulk(pageable, new TransactionFilter(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null));
    }

    public Page<TransactionResponse> getBulk(
            Pageable pageable,
            TransactionFilter filter) {
        return transactionRepository.search(filter, pageable).map(this::_toResponse);
    }

    public Page<TransactionResponse> getCurrentTransactions(
            Authentication authentication,
            Pageable pageable) {
        Customer customer = ownershipService.getCurrentCustomer(authentication);
        List<Long> accountIds = accountRepository.findAllByCustomerId(customer.getId())
                .stream()
                .map(Account::getId)
                .toList();

        if (accountIds.isEmpty()) {
            return Page.empty(pageable);
        }

        return transactionRepository.findAllByAccountIds(accountIds, pageable)
                .map(this::_toResponse);
    }

    public TransactionResponse getCurrentTransaction(
            Authentication authentication,
            Long transactionId) {
        Customer customer = ownershipService.getCurrentCustomer(authentication);
        Transaction transaction = _findEntity(transactionId);
        List<Long> accountIds = accountRepository.findAllByCustomerId(customer.getId())
                .stream()
                .map(Account::getId)
                .toList();

        if (!accountIds.contains(transaction.getSourceAccountId())
                && !accountIds.contains(transaction.getDestinationAccountId())) {
            throw new ForbiddenException("Transaction does not belong to the current customer");
        }

        return _toResponse(transaction);
    }

    @Transactional
    public TransactionResponse deposit(
            Authentication authentication,
            CreateDepositDto dto) {
        _ensureIdempotencyKeyAvailable(dto.getIdempotencyKey());
        Customer customer = ownershipService.getCurrentCustomer(authentication);
        Account destinationAccount = _findOwnedAccount(authentication, dto.getAccountId());
        return _executeCustomerTransaction(
                customer,
                null,
                destinationAccount,
                TransactionType.DEPOSIT,
                dto.getIdempotencyKey(),
                null,
                dto.getAccountId(),
                dto.getAmount(),
                dto.getTransactionFee(),
                dto.getTransactionLocation());
    }

    @Transactional
    public TransactionResponse withdraw(
            Authentication authentication,
            CreateWithdrawalDto dto) {
        _ensureIdempotencyKeyAvailable(dto.getIdempotencyKey());
        Customer customer = ownershipService.getCurrentCustomer(authentication);
        Account sourceAccount = _findOwnedAccount(authentication, dto.getAccountId());
        return _executeCustomerTransaction(
                customer,
                sourceAccount,
                null,
                TransactionType.WITHDRAWAL,
                dto.getIdempotencyKey(),
                dto.getAccountId(),
                null,
                dto.getAmount(),
                dto.getTransactionFee(),
                dto.getTransactionLocation());
    }

    @Transactional
    public TransactionResponse transfer(
            Authentication authentication,
            CreateTransferDto dto) {
        _ensureIdempotencyKeyAvailable(dto.getIdempotencyKey());
        Customer customer = ownershipService.getCurrentCustomer(authentication);
        Account sourceAccount = _findOwnedAccount(authentication, dto.getSourceAccountId());
        Account destinationAccount = accountRepository.findByIdForUpdate(dto.getDestinationAccountId())
                .orElse(null);
        return _executeCustomerTransaction(
                customer,
                sourceAccount,
                destinationAccount,
                TransactionType.TRANSFER,
                dto.getIdempotencyKey(),
                dto.getSourceAccountId(),
                dto.getDestinationAccountId(),
                dto.getAmount(),
                dto.getTransactionFee(),
                dto.getTransactionLocation());
    }

    @Transactional
    public TransactionResponse executeScheduledTransfer(
            Long customerId,
            Long sourceAccountId,
            Long destinationAccountId,
            BigDecimal amount,
            BigDecimal transactionFee,
            String transactionLocation,
            String idempotencyKey) {
        return transactionRepository.findByIdempotencyKey(idempotencyKey)
                .map(this::_toResponse)
                .orElseGet(() -> {
                    Customer customer = customerRepository.findById(customerId)
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "Customer not found: " + customerId));
                    Account sourceAccount = accountRepository
                            .findByIdAndCustomerId(sourceAccountId, customerId)
                            .orElse(null);
                    Account destinationAccount = accountRepository
                            .findByIdForUpdate(destinationAccountId)
                            .orElse(null);

                    return _executeCustomerTransaction(
                            customer,
                            sourceAccount,
                            destinationAccount,
                            TransactionType.TRANSFER,
                            idempotencyKey,
                            sourceAccountId,
                            destinationAccountId,
                            amount,
                            transactionFee,
                            transactionLocation);
                });
    }

    private TransactionResponse _executeCustomerTransaction(
            Customer customer,
            Account sourceAccount,
            Account destinationAccount,
            TransactionType transactionType,
            String idempotencyKey,
            Long sourceAccountId,
            Long destinationAccountId,
            BigDecimal amount,
            BigDecimal transactionFee,
            String transactionLocation) {
        BigDecimal fee = transactionFee == null ? BigDecimal.ZERO : transactionFee;
        Account tierAccount = sourceAccount == null ? destinationAccount : sourceAccount;

        try {
            _validateCustomerTransaction(
                    customer,
                    sourceAccount,
                    destinationAccount,
                    transactionType,
                    amount,
                    fee);

            _applyBalanceChanges(
                    transactionType,
                    sourceAccount,
                    destinationAccount,
                    amount,
                    fee);

            _refreshTier(sourceAccount);
            _refreshTier(destinationAccount);
            _saveAccount(sourceAccount);
            _saveAccount(destinationAccount);

            Transaction transaction = Transaction.builder()
                    .idempotencyKey(idempotencyKey)
                    .transactionType(transactionType)
                    .sourceAccountId(sourceAccountId)
                    .destinationAccountId(destinationAccountId)
                    .amount(amount)
                    .transactionFee(fee)
                    .transactionLocation(transactionLocation)
                    .transactionTime(Instant.now())
                    .tierAtTransaction(tierAccount == null
                            ? AccountTier.BASIC
                            : tierAccount.getTier())
                    .status(TransactionStatus.SUCCESS)
                    .failureReason(null)
                    .build();

            Transaction savedTransaction = transactionRepository.save(transaction);
            eventPublisher.publishEvent(new TransactionCompletedEvent(savedTransaction.getId()));
            return _toResponse(savedTransaction);
        } catch (TransactionRejectedException exception) {
            Transaction failedTransaction = Transaction.builder()
                    .idempotencyKey(idempotencyKey)
                    .transactionType(transactionType)
                    .sourceAccountId(sourceAccountId)
                    .destinationAccountId(destinationAccountId)
                    .amount(amount)
                    .transactionFee(fee)
                    .transactionLocation(transactionLocation)
                    .transactionTime(Instant.now())
                    .tierAtTransaction(tierAccount == null
                            ? AccountTier.BASIC
                            : tierAccount.getTier())
                    .status(TransactionStatus.FAIL)
                    .failureReason(exception.getMessage())
                    .build();

            return _toResponse(transactionRepository.save(failedTransaction));
        }
    }

    private void _validateCustomerTransaction(
            Customer customer,
            Account sourceAccount,
            Account destinationAccount,
            TransactionType transactionType,
            BigDecimal amount,
            BigDecimal transactionFee) {
        if (amount == null || amount.signum() <= 0) {
            throw new TransactionRejectedException("Transaction amount must be positive");
        }

        if (transactionFee.signum() < 0) {
            throw new TransactionRejectedException("Transaction fee cannot be negative");
        }

        if (transactionType == TransactionType.DEPOSIT && destinationAccount == null) {
            throw new TransactionRejectedException("Destination account not found");
        }
        if (transactionType != TransactionType.DEPOSIT && sourceAccount == null) {
            throw new TransactionRejectedException("Source account not found");
        }
        if (transactionType == TransactionType.TRANSFER && destinationAccount == null) {
            throw new TransactionRejectedException("Destination account not found");
        }
        if (transactionType == TransactionType.TRANSFER
                && sourceAccount != null
                && destinationAccount != null
                && sourceAccount.getId().equals(destinationAccount.getId())) {
            throw new TransactionRejectedException(
                    "Source and destination accounts must be different");
        }

        if (!_isUsable(sourceAccount) || !_isUsable(destinationAccount)) {
            throw new TransactionRejectedException(
                    "Only ACTIVE or DORMANT accounts can participate in transactions");
        }

        TransactionLimitProperties.Limits limits = transactionLimitProperties
                .forCustomerType(customer.getCustomerType());
        if (amount.compareTo(limits.perTransaction()) > 0) {
            throw new TransactionRejectedException("Per-transaction limit exceeded");
        }

        List<Long> accountIds = accountRepository.findAllByCustomerId(customer.getId())
                .stream()
                .map(Account::getId)
                .toList();
        DailyWindow dailyWindow = _currentVietnameseDay();
        long transactionCount = transactionRepository.countSuccessfulForAccounts(
                accountIds,
                dailyWindow.from(),
                dailyWindow.to());
        BigDecimal dailyTotal = transactionRepository.sumSuccessfulAmountForAccounts(
                accountIds,
                dailyWindow.from(),
                dailyWindow.to());

        if (transactionCount >= limits.dailyCount()) {
            throw new TransactionRejectedException("Daily transaction count limit exceeded");
        }
        if (dailyTotal.add(amount).compareTo(limits.dailyTotal()) > 0) {
            throw new TransactionRejectedException("Daily transaction amount limit exceeded");
        }
    }

    private boolean _isUsable(Account account) {
        return account == null
                || account.getStatus() == com.corebanking.accounts.AccountStatus.ACTIVE
                || account.getStatus() == com.corebanking.accounts.AccountStatus.DORMANT;
    }

    private void _ensureIdempotencyKeyAvailable(String idempotencyKey) {
        if (transactionRepository.existsByIdempotencyKey(idempotencyKey)) {
            throw new ConflictException(
                    "Idempotency key has already been used: " + idempotencyKey);
        }
    }

    private Account _findOwnedAccount(Authentication authentication, Long accountId) {
        Customer customer = ownershipService.getCurrentCustomer(authentication);
        return accountRepository.findByIdAndCustomerId(accountId, customer.getId())
                .orElseThrow(() -> new ForbiddenException(
                        "Account does not belong to the current customer"));
    }

    private void _saveAccount(Account account) {
        if (account != null) {
            accountRepository.save(account);
        }
    }

    private DailyWindow _currentVietnameseDay() {
        ZoneOffset vietnamOffset = ZoneOffset.ofHours(7);
        LocalDate vietnamDate = LocalDate.now(vietnamOffset);
        Instant from = vietnamDate.atStartOfDay().toInstant(vietnamOffset);
        return new DailyWindow(from, from.plusSeconds(86_400));
    }

    public TransactionResponse update(Long id, UpdateTransactionDto dto) {
        Transaction transaction = _findEntity(id);
        if (dto.getTransactionFee() != null) {
            transaction.setTransactionFee(dto.getTransactionFee());
        }
        if (dto.getTransactionLocation() != null) {
            transaction.setTransactionLocation(dto.getTransactionLocation());
        }

        return _toResponse(transactionRepository.save(transaction));
    }

    public void delete(Long id) {
        transactionRepository.delete(_findEntity(id));
    }

    private Transaction _findEntity(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + id));
    }

    private Account _findAccountForUpdate(Long id) {
        return accountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));
    }

    private void _applyBalanceChanges(
            TransactionType transactionType,
            Account sourceAccount,
            Account destinationAccount,
            BigDecimal amount,
            BigDecimal transactionFee) {
        BigDecimal sourceDebit = amount.add(transactionFee);

        switch (transactionType) {
            case DEPOSIT -> {
                _requireAccount(destinationAccount, "A deposit requires a destination account");
                destinationAccount.setBalance(destinationAccount.getBalance().add(amount));
            }
            case WITHDRAWAL -> {
                _requireAccount(sourceAccount, "A withdrawal requires a source account");
                _debit(sourceAccount, sourceDebit);
            }
            case TRANSFER -> {
                _requireAccount(sourceAccount, "A transfer requires a source account");
                _requireAccount(destinationAccount, "A transfer requires a destination account");
                _debit(sourceAccount, sourceDebit);
                destinationAccount.setBalance(destinationAccount.getBalance().add(amount));
            }
        }
    }

    private void _debit(Account account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new TransactionRejectedException("Insufficient account balance");
        }

        account.setBalance(account.getBalance().subtract(amount));
    }

    private void _requireAccount(Account account, String message) {
        if (account == null) {
            throw new TransactionRejectedException(message);
        }
    }

    private void _refreshTier(Account account) {
        if (account != null) {
            account.setTier(AccountTier.fromBalance(account.getBalance()));
        }
    }

    private TransactionResponse _toResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .idempotencyKey(t.getIdempotencyKey())
                .sourceAccountId(t.getSourceAccountId())
                .destinationAccountId(t.getDestinationAccountId())
                .amount(t.getAmount())
                .transactionType(t.getTransactionType())
                .transactionFee(t.getTransactionFee())
                .transactionLocation(t.getTransactionLocation())
                .transactionTime(t.getTransactionTime())
                .tierAtTransaction(t.getTierAtTransaction())
                .status(t.getStatus())
                .failureReason(t.getFailureReason())
                .build();
    }
}

/*
 * TransactionService overview
 *
 * 1. Basic CRUD APIs - used by STAFF/ADMIN controllers
 *
 * - create(CreateTransactionDto dto)
 * Return: TransactionResponse
 * Creates a transaction from the administrative transaction API, updates the
 * source/destination balances, refreshes account tiers, and saves the result.
 *
 * - getById(Long id)
 * Return: TransactionResponse
 * Gets one transaction by its ID.
 *
 * - getBulk(Pageable pageable)
 * Return: Page<TransactionResponse>
 * Gets all transactions with pagination.
 *
 * - update(Long id, UpdateTransactionDto dto)
 * Return: TransactionResponse
 * Updates editable transaction fields such as fee and location.
 *
 * - delete(Long id)
 * Return: void
 * Deletes one transaction by its ID.
 *
 *
 * 2. limited APIs for customers - used by the authenticated customer
 * The "Current" = Owner checked
 *
 * - getCurrentTransactions(Authentication authentication, Pageable pageable)
 * Return: Page<TransactionResponse>
 * Gets PAGINATED transactions related to the current customer's accounts.
 *
 * - getCurrentTransaction(Authentication authentication, Long transactionId)
 * Return: TransactionResponse
 * Gets ONE transaction after checking that it belongs to one of the current
 * customer's accounts. Ownership failure is rejected with HTTP 403.
 *
 * - deposit(Authentication authentication, CreateDepositDto dto)
 * Return: TransactionResponse
 * Deposits money into an account owned by the current customer.
 *
 * - withdraw(Authentication authentication, CreateWithdrawalDto dto)
 * Return: TransactionResponse
 * Withdraws money from an account owned by the current customer.
 *
 * - transfer(Authentication authentication, CreateTransferDto dto)
 * Return: TransactionResponse
 * Transfers money from an owned source account to a destination account.
 * The source account ownership is checked before processing.
 *
 *
 * 3. Private helpers
 *
 * - _executeCustomerTransaction(...)
 * Return: TransactionResponse
 * Shared workflow for deposit, withdrawal, and transfer. It validates the
 * operation, changes balances, saves SUCCESS transactions, and saves FAIL
 * transactions when a business rule rejects the operation.
 *
 * - _validateCustomerTransaction(...)
 * Return: void
 * Checks amount, fee, account status, balance-related prerequisites, customer
 * type limits, daily amount limits, and daily transaction count limits.
 * Used by _executeCustomerTransaction(...).
 *
 * - _isUsable(Account account)
 * Return: boolean
 * Checks whether an account can participate in a transaction. Only ACTIVE and
 * DORMANT accounts are usable. Used by _validateCustomerTransaction(...).
 *
 * - _findOwnedAccount(Authentication authentication, Long accountId)
 * Return: Account
 * Loads an account belonging to the current customer. Used by deposit(...),
 * withdraw(...), and transfer(...).
 *
 * - _saveAccount(Account account)
 * Return: void
 * Saves an account only when it is not null. Used after balance changes.
 *
 * - _currentVietnameseDay()
 * Return: DailyWindow
 * Creates the start and end instants of the current day in UTC+7. Used when
 * calculating daily transaction limits.
 *
 * - _findEntity(Long id)
 * Return: Transaction
 * Loads a transaction or throws a not-found exception. Used by CRUD methods
 * and getCurrentTransaction(...).
 *
 * - _findAccountForUpdate(Long id)
 * Return: Account
 * Loads an account with a pessimistic write lock. Used by create(...).
 *
 * - _applyBalanceChanges(...)
 * Return: void
 * Applies deposit, withdrawal, or transfer balance changes. Used by create(...)
 * and _executeCustomerTransaction(...).
 *
 * - _debit(Account account, BigDecimal amount)
 * Return: void
 * Subtracts money from an account after checking its balance. Used by
 * _applyBalanceChanges(...).
 *
 * - _requireAccount(Account account, String message)
 * Return: void
 * Ensures that a required source or destination account exists. Used by
 * _applyBalanceChanges(...).
 *
 * - _refreshTier(Account account)
 * Return: void
 * Recalculates the account tier from its balance. Used after balance changes.
 *
 * - _toResponse(Transaction transaction)
 * Return: TransactionResponse
 * Converts the JPA entity to the response DTO used by all public methods.
 */
