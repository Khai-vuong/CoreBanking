package com.corebanking.fileexport;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.corebanking.accounts.Account;

public record StatementExportData(
        Account account,
        String customerName,
        LocalDate fromDate,
        LocalDate toDate,
        List<StatementTransactionRow> rows,
        BigDecimal totalDebit,
        BigDecimal totalCredit,
        BigDecimal totalFee,
        BigDecimal endingBalance) {
}
