package com.corebanking.accountstatushistory;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/account-status-history")
public class AccountStatusHistoryController {
    private final AccountStatusHistoryService accountStatusHistoryService;

    public AccountStatusHistoryController(AccountStatusHistoryService accountStatusHistoryService) {
        this.accountStatusHistoryService = accountStatusHistoryService;
    }
}
