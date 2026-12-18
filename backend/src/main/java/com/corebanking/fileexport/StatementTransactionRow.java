package com.corebanking.fileexport;

import java.math.BigDecimal;
import java.time.Instant;

import com.corebanking.transactions.TransactionType;

public record StatementTransactionRow(
        Instant transactionTime,
        BigDecimal debit,
        BigDecimal credit,
        BigDecimal fee,
        BigDecimal balance,
        TransactionType transactionType,
        String senderName,
        String receiverName) {
}
