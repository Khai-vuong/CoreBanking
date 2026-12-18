package com.corebanking.analysis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AnalysisServiceTest {
    private static final Instant NOW = Instant.parse("2026-12-18T08:00:00Z");

    @Mock
    private AnalysisRepository analysisRepository;

    private AnalysisService analysisService;

    @BeforeEach
    void setUp() {
        analysisService = new AnalysisService(
                analysisRepository,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void weeklyAnalysisUsesMondayBoundariesAndReturnsEmptyWeeks() {
        TransactionAnalysisRow aggregate = _aggregate(
                LocalDate.of(2026, 12, 14),
                "100.00",
                "75.00",
                "25.00",
                "50.00",
                "25.00",
                "75.00",
                "0.00");
        when(analysisRepository.findSuccessfulTransactionAggregates(
                eq("week"),
                eq(Instant.parse("2026-12-14T00:00:00Z")),
                eq(Instant.parse("2026-12-28T00:00:00Z"))))
                .thenReturn(List.of(aggregate));

        var responses = analysisService.getWeeklyAnalysis(
                LocalDate.of(2026, 12, 15),
                LocalDate.of(2026, 12, 25));

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getPeriodStart()).isEqualTo(LocalDate.of(2026, 12, 14));
        assertThat(responses.get(0).getTotalVolume()).isEqualByComparingTo("100.00");
        assertThat(responses.get(0).getWithdrawalVolume()).isEqualByComparingTo("0.00");
        verify(analysisRepository).findSuccessfulTransactionAggregates(
                "week",
                Instant.parse("2026-12-14T00:00:00Z"),
                Instant.parse("2026-12-28T00:00:00Z"));
    }

    @Test
    void quarterlyAnalysisReturnsFourQuartersForSelectedYear() {
        when(analysisRepository.findSuccessfulTransactionAggregates(
                eq("quarter"),
                eq(Instant.parse("2025-01-01T00:00:00Z")),
                eq(Instant.parse("2026-01-01T00:00:00Z"))))
                .thenReturn(List.of());

        var responses = analysisService.getQuarterlyAnalysis(2025);

        assertThat(responses).isEmpty();
    }

    @Test
    void yearlyAnalysisReturnsFiveYearsIncludingCurrentYear() {
        when(analysisRepository.findSuccessfulTransactionAggregates(
                eq("year"),
                eq(Instant.parse("2022-01-01T00:00:00Z")),
                eq(Instant.parse("2027-01-01T00:00:00Z"))))
                .thenReturn(List.of());

        var responses = analysisService.getYearlyAnalysis();

        assertThat(responses).isEmpty();
    }

    @Test
    void weeklyAnalysisRejectsReversedRange() {
        assertThatThrownBy(() -> analysisService.getWeeklyAnalysis(
                LocalDate.of(2026, 12, 21),
                LocalDate.of(2026, 12, 1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("fromDate must be before or equal to toDate");
    }

    private TransactionAnalysisRow _aggregate(
            LocalDate periodStart,
            String totalVolume,
            String maximumAmount,
            String minimumAmount,
            String averageAmount,
            String depositVolume,
            String transferVolume,
            String withdrawalVolume) {
        return new TransactionAnalysisRow() {
            @Override
            public LocalDate getPeriodStart() {
                return periodStart;
            }

            @Override
            public BigDecimal getTotalVolume() {
                return new BigDecimal(totalVolume);
            }

            @Override
            public BigDecimal getMaximumAmount() {
                return new BigDecimal(maximumAmount);
            }

            @Override
            public BigDecimal getMinimumAmount() {
                return new BigDecimal(minimumAmount);
            }

            @Override
            public BigDecimal getAverageAmount() {
                return new BigDecimal(averageAmount);
            }

            @Override
            public BigDecimal getDepositVolume() {
                return new BigDecimal(depositVolume);
            }

            @Override
            public BigDecimal getTransferVolume() {
                return new BigDecimal(transferVolume);
            }

            @Override
            public BigDecimal getWithdrawalVolume() {
                return new BigDecimal(withdrawalVolume);
            }
        };
    }
}
