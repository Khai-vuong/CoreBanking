package com.corebanking.analysis.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TransactionAnalysisResponse {
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private BigDecimal totalVolume;
    private BigDecimal maximumAmount;
    private BigDecimal minimumAmount;
    private BigDecimal averageAmount;
    private BigDecimal depositVolume;
    private BigDecimal transferVolume;
    private BigDecimal withdrawalVolume;
}
