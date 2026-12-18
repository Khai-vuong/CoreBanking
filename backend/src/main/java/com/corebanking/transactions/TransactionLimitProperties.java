package com.corebanking.transactions;

import java.math.BigDecimal;

import com.corebanking.customers.CustomerType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class TransactionLimitProperties {
    private static final BigDecimal MILLION_VND = BigDecimal.valueOf(1_000_000);

    @Value("${TRANSACTION_LIMIT_PERSONAL_PER_TRANSACTION_MILLION:100}")
    private BigDecimal personalPerTransaction;

    @Value("${TRANSACTION_LIMIT_PERSONAL_DAILY_TOTAL_MILLION:500}")
    private BigDecimal personalDailyTotal;

    @Value("${TRANSACTION_LIMIT_PERSONAL_DAILY_COUNT:20}")
    private long personalDailyCount;

    @Value("${TRANSACTION_LIMIT_VIP_PER_TRANSACTION_MILLION:500}")
    private BigDecimal vipPerTransaction;

    @Value("${TRANSACTION_LIMIT_VIP_DAILY_TOTAL_MILLION:2000}")
    private BigDecimal vipDailyTotal;

    @Value("${TRANSACTION_LIMIT_VIP_DAILY_COUNT:50}")
    private long vipDailyCount;

    @Value("${TRANSACTION_LIMIT_ORGANIZATION_PER_TRANSACTION_MILLION:1000}")
    private BigDecimal organizationPerTransaction;

    @Value("${TRANSACTION_LIMIT_ORGANIZATION_DAILY_TOTAL_MILLION:5000}")
    private BigDecimal organizationDailyTotal;

    @Value("${TRANSACTION_LIMIT_ORGANIZATION_DAILY_COUNT:200}")
    private long organizationDailyCount;

    public Limits forCustomerType(CustomerType customerType) {
        return switch (customerType) {
            case VIP -> _toVnd(vipPerTransaction, vipDailyTotal, vipDailyCount);
            case ORGANIZATION -> _toVnd(
                    organizationPerTransaction,
                    organizationDailyTotal,
                    organizationDailyCount);
            case PERSONAL -> _toVnd(
                    personalPerTransaction,
                    personalDailyTotal,
                    personalDailyCount);
        };
    }

    private Limits _toVnd(
            BigDecimal perTransactionMillion,
            BigDecimal dailyTotalMillion,
            long dailyCount) {
        return new Limits(
                perTransactionMillion.multiply(MILLION_VND),
                dailyTotalMillion.multiply(MILLION_VND),
                dailyCount);
    }

    public record Limits(
            BigDecimal perTransaction,
            BigDecimal dailyTotal,
            long dailyCount) {
    }
}
