package com.corebanking.transactions;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionFilter(
        LocalDate fromDate,
        LocalDate toDate,
        BigDecimal minAmount,
        BigDecimal maxAmount,
        TransactionType transactionType,
        TransactionStatus status,
        String transactionLocation,
        String senderName,
        String receiverName) {
}
