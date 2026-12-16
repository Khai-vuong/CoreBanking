package com.corebanking.transactions.dtos;

import java.math.BigDecimal;
import java.time.Instant;

import com.corebanking.transactions.TransactionType;

public record TransactionResponse(Long id, Long sourceAccountId, Long destinationAccountId, BigDecimal amount,
                                  TransactionType transactionType,
                                  BigDecimal transactionFee, String transactionLocation, Instant transactionTime) {
}
