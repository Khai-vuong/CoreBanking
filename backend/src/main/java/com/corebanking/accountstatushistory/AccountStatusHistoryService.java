package com.corebanking.accountstatushistory;

import org.springframework.stereotype.Service;

@Service
public class AccountStatusHistoryService {
    private final AccountStatusHistoryRepository accountStatusHistoryRepository;

    public AccountStatusHistoryService(AccountStatusHistoryRepository accountStatusHistoryRepository) {
        this.accountStatusHistoryRepository = accountStatusHistoryRepository;
    }
}
