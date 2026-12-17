package com.corebanking.accounts;

import java.math.BigDecimal;

public enum AccountTier {
    BASIC,
    SILVER,
    GOLD,
    PLATINUM,
    DIAMOND;

    private static final BigDecimal SILVER_MINIMUM = new BigDecimal("10000000");
    private static final BigDecimal GOLD_MINIMUM = new BigDecimal("100000000");
    private static final BigDecimal PLATINUM_MINIMUM = new BigDecimal("500000000");
    private static final BigDecimal DIAMOND_MINIMUM = new BigDecimal("2000000000");

    public static AccountTier fromBalance(BigDecimal balance) {
        BigDecimal normalizedBalance = balance == null ? BigDecimal.ZERO : balance;

        if (normalizedBalance.compareTo(DIAMOND_MINIMUM) >= 0) {
            return DIAMOND;
        }

        if (normalizedBalance.compareTo(PLATINUM_MINIMUM) >= 0) {
            return PLATINUM;
        }

        if (normalizedBalance.compareTo(GOLD_MINIMUM) >= 0) {
            return GOLD;
        }

        if (normalizedBalance.compareTo(SILVER_MINIMUM) >= 0) {
            return SILVER;
        }

        return BASIC;
    }
}
