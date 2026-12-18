package com.corebanking.security;

import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FraudDetectionConfig {
    private final BigDecimal largeTransactionThreshold;
    private final long velocityWindowMinutes;
    private final long velocityCountThreshold;

    public FraudDetectionConfig(
            @Value("${SECURITY_FRAUD_LARGE_TRANSACTION_THRESHOLD:100000000}")
            BigDecimal largeTransactionThreshold,
            @Value("${SECURITY_FRAUD_VELOCITY_WINDOW_MINUTES:10}")
            long velocityWindowMinutes,
            @Value("${SECURITY_FRAUD_VELOCITY_COUNT_THRESHOLD:3}")
            long velocityCountThreshold) {
        this.largeTransactionThreshold = largeTransactionThreshold;
        this.velocityWindowMinutes = velocityWindowMinutes;
        this.velocityCountThreshold = velocityCountThreshold;
    }

    public BigDecimal getLargeTransactionThreshold() {
        return largeTransactionThreshold;
    }

    public long getVelocityWindowMinutes() {
        return velocityWindowMinutes;
    }

    public long getVelocityCountThreshold() {
        return velocityCountThreshold;
    }
}
