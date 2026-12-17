package com.corebanking.accountstatushistory;

import com.corebanking.accounts.Account;
import com.corebanking.accounts.AccountStatus;
import com.corebanking.users.User;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class AccountStatusHistoryService {
    private final AccountStatusHistoryRepository accountStatusHistoryRepository;

    public AccountStatusHistoryService(AccountStatusHistoryRepository accountStatusHistoryRepository) {
        this.accountStatusHistoryRepository = accountStatusHistoryRepository;
    }

    public void recordStatusChange(
            Account account,
            AccountStatus oldStatus,
            AccountStatus newStatus,
            String reason,
            User changedBy) {
        AccountStatusHistory history = AccountStatusHistory.builder()
                .accountId(account.getId())
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .reason(reason)
                .changedByUserId(changedBy.getId())
                .createdAt(Instant.now())
                .build();

        accountStatusHistoryRepository.save(history);
    }
}
