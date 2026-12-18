package com.corebanking.analysis;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface TransactionAnalysisRow {
    LocalDate getPeriodStart();

    BigDecimal getTotalVolume();

    BigDecimal getMaximumAmount();

    BigDecimal getMinimumAmount();

    BigDecimal getAverageAmount();

    BigDecimal getDepositVolume();

    BigDecimal getTransferVolume();

    BigDecimal getWithdrawalVolume();
}
