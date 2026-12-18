package com.corebanking.transactions.dtos;

import java.math.BigDecimal;
import java.time.Instant;

import com.corebanking.transactions.TransactionType;
import com.corebanking.transactions.TransactionStatus;
import com.corebanking.accounts.AccountTier;
import lombok.Builder;

@Builder
public record TransactionResponse(
        Long id,
        String idempotencyKey,
        Long sourceAccountId,
        Long destinationAccountId,
        BigDecimal amount,
        TransactionType transactionType,
        BigDecimal transactionFee,
        String transactionLocation,
        Instant transactionTime,
        AccountTier tierAtTransaction,
        TransactionStatus status,
        String failureReason) {
}
