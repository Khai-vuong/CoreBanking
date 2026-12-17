package com.corebanking.accounts;

import com.corebanking.accounts.dtos.AccountResponse;
import com.corebanking.accounts.dtos.CreateAccountDto;
import com.corebanking.accounts.dtos.UpdateAccountDto;
import com.corebanking.shared.ResourceNotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class AccountService {
    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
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

        return toResponse(accountRepository.save(account));
    }

    public AccountResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    public Page<AccountResponse> getBulk(Pageable pageable) {
        return accountRepository.findAll(pageable).map(this::toResponse);
    }

    public AccountResponse update(Long id, UpdateAccountDto dto) {
        Account account = findEntity(id);
        if (dto.getTransactionLimit() != null) {
            account.setTransactionLimit(dto.getTransactionLimit());
        }
        if (dto.getStatus() != null) {
            account.setStatus(dto.getStatus());
        }

        return toResponse(accountRepository.save(account));
    }

    public void delete(Long id) {
        accountRepository.delete(findEntity(id));
    }

    private Account findEntity(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));
    }

    private AccountResponse toResponse(Account account) {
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
