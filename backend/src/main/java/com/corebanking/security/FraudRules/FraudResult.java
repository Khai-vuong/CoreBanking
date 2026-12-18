package com.corebanking.security.FraudRules;

public record FraudResult(boolean positive, String reason) {
    public static FraudResult positive(String reason) {
        return new FraudResult(true, reason);
    }

    public static FraudResult negative() {
        return new FraudResult(false, null);
    }
}
