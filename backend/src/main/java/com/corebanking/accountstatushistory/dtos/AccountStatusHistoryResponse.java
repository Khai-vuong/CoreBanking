package com.corebanking.accountstatushistory.dtos;

import java.time.Instant;

import com.corebanking.accounts.AccountStatus;

public record AccountStatusHistoryResponse(Long id, Long accountId, AccountStatus oldStatus,
                                           AccountStatus newStatus, String reason, Long changedByUserId,
                                           Instant createdAt) {
}
