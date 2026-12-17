package com.corebanking.accounts.dtos;

import java.math.BigDecimal;
import java.time.Instant;

import com.corebanking.accounts.AccountStatus;
import com.corebanking.accounts.AccountTier;
import lombok.Builder;

@Builder
public record AccountResponse(
        Long id,
        Long customerId,
        BigDecimal balance,
        BigDecimal transactionLimit,
        Instant createdAt,
        AccountStatus status,
        AccountTier tier) {
}
