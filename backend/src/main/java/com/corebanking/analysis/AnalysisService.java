package com.corebanking.analysis;

import com.corebanking.analysis.dtos.TransactionAnalysisResponse;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AnalysisService {
    private static final String WEEK = "week";
    private static final String QUARTER = "quarter";
    private static final String YEAR = "year";
    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final AnalysisRepository analysisRepository;
    private final Clock clock;

    @Autowired
    public AnalysisService(AnalysisRepository analysisRepository) {
        this(analysisRepository, Clock.systemUTC());
    }

    AnalysisService(AnalysisRepository analysisRepository, Clock clock) {
        this.analysisRepository = analysisRepository;
        this.clock = clock;
    }

    public List<TransactionAnalysisResponse> getWeeklyAnalysis(
            LocalDate fromDate,
            LocalDate toDate) {
        LocalDate today = LocalDate.now(clock);
        LocalDate firstWeek = startOfWeek(fromDate == null ? today : fromDate);
        LocalDate lastWeek = startOfWeek(toDate == null ? today : toDate);

        validateRange(firstWeek, lastWeek);

        List<TransactionAnalysisRow> aggregates = findAggregates(
                WEEK,
                firstWeek,
                lastWeek.plusWeeks(1));
        Map<LocalDate, TransactionAnalysisRow> aggregateByPeriod = indexByPeriod(aggregates);

        return buildResponses(
                firstWeek,
                lastWeek,
                period -> period.plusWeeks(1),
                aggregateByPeriod);
    }

    public List<TransactionAnalysisResponse> getQuarterlyAnalysis(Integer year) {
        int selectedYear = year == null ? LocalDate.now(clock).getYear() : year;
        LocalDate firstQuarter = LocalDate.of(selectedYear, 1, 1);
        LocalDate nextYear = firstQuarter.plusYears(1);
        List<TransactionAnalysisRow> aggregates = findAggregates(
                QUARTER,
                firstQuarter,
                nextYear);
        Map<LocalDate, TransactionAnalysisRow> aggregateByPeriod = indexByPeriod(aggregates);

        return buildResponses(
                firstQuarter,
                firstQuarter.plusMonths(9),
                period -> period.plusMonths(3),
                aggregateByPeriod);
    }

    public List<TransactionAnalysisResponse> getYearlyAnalysis() {
        int currentYear = LocalDate.now(clock).getYear();
        LocalDate firstYear = LocalDate.of(currentYear - 4, 1, 1);
        LocalDate nextYear = LocalDate.of(currentYear + 1, 1, 1);
        List<TransactionAnalysisRow> aggregates = findAggregates(
                YEAR,
                firstYear,
                nextYear);
        Map<LocalDate, TransactionAnalysisRow> aggregateByPeriod = indexByPeriod(aggregates);

        return buildResponses(
                firstYear,
                LocalDate.of(currentYear, 1, 1),
                period -> period.plusYears(1),
                aggregateByPeriod);
    }

    private List<TransactionAnalysisRow> findAggregates(
            String period,
            LocalDate fromDate,
            LocalDate toDateExclusive) {
        Instant fromTime = fromDate.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant toTime = toDateExclusive.atStartOfDay(ZoneOffset.UTC).toInstant();

        return analysisRepository.findSuccessfulTransactionAggregates(
                period,
                fromTime,
                toTime);
    }

    private List<TransactionAnalysisResponse> buildResponses(
            LocalDate firstPeriod,
            LocalDate lastPeriod,
            UnaryOperator<LocalDate> nextPeriod,
            Map<LocalDate, TransactionAnalysisRow> aggregateByPeriod) {
        List<TransactionAnalysisResponse> responses = new ArrayList<>();

        for (LocalDate period = firstPeriod;
                !period.isAfter(lastPeriod);
                period = nextPeriod.apply(period)) {
            TransactionAnalysisRow aggregate = aggregateByPeriod.get(period);
            LocalDate periodEnd = nextPeriod
                    .apply(period)
                    .minusDays(1);

            if (hasVolume(aggregate)) {
                responses.add(toResponse(period, periodEnd, aggregate));
            }
        }

        return responses;
    }

    private TransactionAnalysisResponse toResponse(
            LocalDate periodStart,
            LocalDate periodEnd,
            TransactionAnalysisRow aggregate) {
        return TransactionAnalysisResponse.builder()
                .periodStart(periodStart)
                .periodEnd(periodEnd)
                .totalVolume(aggregate.getTotalVolume())
                .maximumAmount(aggregate.getMaximumAmount())
                .minimumAmount(aggregate.getMinimumAmount())
                .averageAmount(aggregate.getAverageAmount())
                .depositVolume(aggregate.getDepositVolume())
                .transferVolume(aggregate.getTransferVolume())
                .withdrawalVolume(aggregate.getWithdrawalVolume())
                .build();
    }

    private boolean hasVolume(TransactionAnalysisRow aggregate) {
        return aggregate != null
                && aggregate.getTotalVolume() != null
                && aggregate.getTotalVolume()
                        .compareTo(ZERO) > 0;
    }

    private Map<LocalDate, TransactionAnalysisRow> indexByPeriod(
            List<TransactionAnalysisRow> aggregates) {
        Map<LocalDate, TransactionAnalysisRow> aggregateByPeriod = new HashMap<>();
        for (TransactionAnalysisRow aggregate : aggregates) {
            aggregateByPeriod.put(aggregate.getPeriodStart(), aggregate);
        }

        return aggregateByPeriod;
    }

    private LocalDate startOfWeek(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private void validateRange(LocalDate firstPeriod, LocalDate lastPeriod) {
        if (firstPeriod.isAfter(lastPeriod)) {
            throw new IllegalArgumentException("fromDate must be before or equal to toDate");
        }
    }
}
