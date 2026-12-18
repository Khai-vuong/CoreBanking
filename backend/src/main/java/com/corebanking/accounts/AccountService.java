package com.corebanking.accounts;

import com.corebanking.accountstatushistory.AccountStatusHistoryService;
import com.corebanking.auth.OwnershipService;
import com.corebanking.accounts.dtos.AccountResponse;
import com.corebanking.accounts.dtos.CreateAccountDto;
import com.corebanking.accounts.dtos.CreateOwnAccountDto;
import com.corebanking.accounts.dtos.UpdateAccountDto;
import com.corebanking.customers.Customer;
import com.corebanking.shared.ForbiddenException;
import com.corebanking.shared.ResourceNotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final OwnershipService ownershipService;
    private final AccountStatusHistoryService accountStatusHistoryService;

    public AccountService(
            AccountRepository accountRepository,
            OwnershipService ownershipService,
            AccountStatusHistoryService accountStatusHistoryService) {
        this.accountRepository = accountRepository;
        this.ownershipService = ownershipService;
        this.accountStatusHistoryService = accountStatusHistoryService;
    }

    public AccountResponse create(CreateAccountDto dto) {
        Account account = Account.builder()
                .customerId(dto.getCustomerId())
                .balance(dto.getBalance() == null ? BigDecimal.ZERO : dto.getBalance())
                .transactionLimit(dto.getTransactionLimit())
                .createdAt(Instant.now())
                .status(dto.getStatus() == null ? AccountStatus.ACTIVE : dto.getStatus())
                .tier(AccountTier.fromBalance(dto.getBalance()))
                .build();

        return _toResponse(accountRepository.save(account));
    }

    public AccountResponse getById(Long id) {
        return _toResponse(_findEntity(id));
    }

    public Page<AccountResponse> getCurrentAccounts(
            Authentication authentication,
            Pageable pageable) {
        Customer customer = ownershipService.getCurrentCustomer(authentication);
        return accountRepository.findAllByCustomerId(customer.getId(), pageable)
                .map(this::_toResponse);
    }

    public AccountResponse getCurrentAccount(
            Authentication authentication,
            Long accountId) {
        Account account = _findOwnedEntity(authentication, accountId);
        return _toResponse(account);
    }

    public AccountResponse createForCurrentCustomer(
            Authentication authentication,
            CreateOwnAccountDto dto) {
        Customer customer = ownershipService.getCurrentCustomer(authentication);
        Account account = Account.builder()
                .customerId(customer.getId())
                .balance(BigDecimal.ZERO)
                .transactionLimit(dto.getTransactionLimit())
                .createdAt(Instant.now())
                .status(AccountStatus.PENDING)
                .tier(AccountTier.BASIC)
                .build();

        return _toResponse(accountRepository.save(account));
    }

    @Transactional
    public AccountResponse lockCurrentAccount(
            Authentication authentication,
            Long accountId) {
        Account account = _findOwnedEntity(authentication, accountId);
        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new ForbiddenException("A closed account cannot be locked");
        }

        if (account.getStatus() != AccountStatus.LOCKED) {
            AccountStatus oldStatus = account.getStatus();
            account.setStatus(AccountStatus.LOCKED);
            Account savedAccount = accountRepository.save(account);
            accountStatusHistoryService.recordStatusChange(
                    savedAccount,
                    oldStatus,
                    AccountStatus.LOCKED,
                    "Locked by account owner",
                    ownershipService.getCurrentUser(authentication));
            return _toResponse(savedAccount);
        }

        return _toResponse(account);
    }

    public Page<AccountResponse> getBulk(Pageable pageable) {
        return accountRepository.findAll(pageable).map(this::_toResponse);
    }

    @Transactional
    public AccountResponse update(
            Authentication authentication,
            Long id,
            UpdateAccountDto dto) {
        Account account = _findEntity(id);
        AccountStatus oldStatus = account.getStatus();
        if (dto.getTransactionLimit() != null) {
            account.setTransactionLimit(dto.getTransactionLimit());
        }
        if (dto.getStatus() != null) {
            account.setStatus(dto.getStatus());
        }

        Account savedAccount = accountRepository.save(account);

        if (dto.getStatus() != null && oldStatus != dto.getStatus()) {
            accountStatusHistoryService.recordStatusChange(
                    savedAccount,
                    oldStatus,
                    savedAccount.getStatus(),
                    dto.getReason() == null ? "Account status updated" : dto.getReason(),
                    ownershipService.getCurrentUser(authentication));
        }

        return _toResponse(savedAccount);
    }

    public void delete(Long id) {
        accountRepository.delete(_findEntity(id));
    }

    private Account _findEntity(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));
    }

    private Account _findOwnedEntity(Authentication authentication, Long accountId) {
        Customer customer = ownershipService.getCurrentCustomer(authentication);
        return accountRepository.findByIdAndCustomerId(accountId, customer.getId())
                .orElseThrow(() -> new ForbiddenException("Account does not belong to the current customer"));
    }

    private AccountResponse _toResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .customerId(account.getCustomerId())
                .balance(account.getBalance())
                .transactionLimit(account.getTransactionLimit())
                .createdAt(account.getCreatedAt())
                .status(account.getStatus())
                .tier(account.getTier())
                .build();
    }
}
