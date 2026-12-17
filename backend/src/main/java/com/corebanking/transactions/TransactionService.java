package com.corebanking.transactions;

import com.corebanking.accounts.Account;
import com.corebanking.accounts.AccountRepository;
import com.corebanking.accounts.AccountTier;
import com.corebanking.transactions.dtos.CreateTransactionDto;
import com.corebanking.transactions.dtos.TransactionResponse;
import com.corebanking.transactions.dtos.UpdateTransactionDto;
import com.corebanking.shared.ResourceNotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public TransactionService(
            TransactionRepository transactionRepository,
            AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public TransactionResponse create(CreateTransactionDto dto) {
        BigDecimal transactionFee = dto.getTransactionFee() == null
                ? BigDecimal.ZERO
                : dto.getTransactionFee();

        Account sourceAccount = null;
        Account destinationAccount = null;

        if (dto.getSourceAccountId() != null) {
            sourceAccount = findAccountForUpdate(dto.getSourceAccountId());
        }

        if (dto.getDestinationAccountId() != null) {
            destinationAccount = findAccountForUpdate(dto.getDestinationAccountId());
        }

        Account tierAccount = sourceAccount == null ? destinationAccount : sourceAccount;
        if (tierAccount == null) {
            throw new IllegalArgumentException(
                    "A transaction must have a source account or destination account");
        }

        Transaction transaction = Transaction.builder()
                .transactionType(dto.getTransactionType())
                .sourceAccountId(dto.getSourceAccountId())
                .destinationAccountId(dto.getDestinationAccountId())
                .amount(dto.getAmount())
                .transactionFee(transactionFee)
                .transactionLocation(dto.getTransactionLocation())
                .transactionTime(Instant.now())
                .tierAtTransaction(tierAccount.getTier())
                .build();

        applyBalanceChanges(
                dto.getTransactionType(),
                sourceAccount,
                destinationAccount,
                dto.getAmount(),
                transactionFee);

        refreshTier(sourceAccount);
        refreshTier(destinationAccount);

        Account savedSourceAccount = sourceAccount == null
                ? null
                : accountRepository.save(sourceAccount);
        Account savedDestinationAccount = destinationAccount == null
                ? null
                : accountRepository.save(destinationAccount);

        Transaction savedTransaction = transactionRepository.save(transaction);
        refreshTier(savedSourceAccount);
        refreshTier(savedDestinationAccount);

        return toResponse(savedTransaction);
    }

    public TransactionResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    public Page<TransactionResponse> getBulk(Pageable pageable) {
        return transactionRepository.findAll(pageable).map(this::toResponse);
    }

    public TransactionResponse update(Long id, UpdateTransactionDto dto) {
        Transaction transaction = findEntity(id);
        if (dto.getTransactionFee() != null) {
            transaction.setTransactionFee(dto.getTransactionFee());
        }
        if (dto.getTransactionLocation() != null) {
            transaction.setTransactionLocation(dto.getTransactionLocation());
        }

        return toResponse(transactionRepository.save(transaction));
    }

    public void delete(Long id) {
        transactionRepository.delete(findEntity(id));
    }

    private Transaction findEntity(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + id));
    }

    private Account findAccountForUpdate(Long id) {
        return accountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));
    }

    private void applyBalanceChanges(
            TransactionType transactionType,
            Account sourceAccount,
            Account destinationAccount,
            BigDecimal amount,
            BigDecimal transactionFee) {
        BigDecimal sourceDebit = amount.add(transactionFee);

        switch (transactionType) {
            case DEPOSIT -> {
                requireAccount(destinationAccount, "A deposit requires a destination account");
                destinationAccount.setBalance(destinationAccount.getBalance().add(amount));
            }
            case WITHDRAWAL -> {
                requireAccount(sourceAccount, "A withdrawal requires a source account");
                debit(sourceAccount, sourceDebit);
            }
            case TRANSFER -> {
                requireAccount(sourceAccount, "A transfer requires a source account");
                requireAccount(destinationAccount, "A transfer requires a destination account");
                debit(sourceAccount, sourceDebit);
                destinationAccount.setBalance(destinationAccount.getBalance().add(amount));
            }
        }
    }

    private void debit(Account account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient account balance");
        }

        account.setBalance(account.getBalance().subtract(amount));
    }

    private void requireAccount(Account account, String message) {
        if (account == null) {
            throw new IllegalArgumentException(message);
        }
    }

    private void refreshTier(Account account) {
        if (account != null) {
            account.setTier(AccountTier.fromBalance(account.getBalance()));
        }
    }

    private TransactionResponse toResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .sourceAccountId(t.getSourceAccountId())
                .destinationAccountId(t.getDestinationAccountId())
                .amount(t.getAmount())
                .transactionType(t.getTransactionType())
                .transactionFee(t.getTransactionFee())
                .transactionLocation(t.getTransactionLocation())
                .transactionTime(t.getTransactionTime())
                .tierAtTransaction(t.getTierAtTransaction())
                .build();
    }
}
