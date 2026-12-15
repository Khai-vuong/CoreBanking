package com.corebanking.transactions.dtos;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(Long id, Long accountId, BigDecimal amount, String transactionType,
                                  BigDecimal transactionFee, String transactionLocation, Instant transactionTime) {
}
