package com.corebanking.accounts.dtos;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(Long id, Long customerId, BigDecimal balance, BigDecimal transactionLimit,
                              Instant createdAt, String status) {
}
