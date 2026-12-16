package com.corebanking.accounts.dtos;

import java.math.BigDecimal;
import java.time.Instant;

import com.corebanking.accounts.AccountStatus;

public record AccountResponse(Long id, Long customerId, BigDecimal balance, BigDecimal transactionLimit,
                              Instant createdAt, AccountStatus status) {
}
