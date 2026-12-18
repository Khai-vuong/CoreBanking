package com.corebanking.security.FraudRules;

import com.corebanking.security.FraudDetectionConfig;
import com.corebanking.security.FraudDetectionRepository;
import com.corebanking.transactions.Transaction;
import com.corebanking.transactions.TransactionStatus;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class VelocityCountFraudRule implements iFraudRule {
    private static final String REASON =
            "HIGH_VELOCITY: too many source transactions in the configured time window";

    private final FraudDetectionRepository fraudDetectionRepository;
    private final FraudDetectionConfig config;

    public VelocityCountFraudRule(
            FraudDetectionRepository fraudDetectionRepository,
            FraudDetectionConfig config) {
        this.fraudDetectionRepository = fraudDetectionRepository;
        this.config = config;
    }

    @Override
    public FraudResult evaluate(Transaction transaction) {
        if (transaction.getSourceAccountId() == null
                || transaction.getTransactionTime() == null) {
            return FraudResult.negative();
        }

        Instant fromTime = transaction.getTransactionTime()
                .minus(Duration.ofMinutes(config.getVelocityWindowMinutes()));
        long transactionCount = fraudDetectionRepository.countSuccessfulSourceTransactions(
                transaction.getSourceAccountId(),
                TransactionStatus.SUCCESS,
                fromTime,
                transaction.getTransactionTime());

        if (transactionCount >= config.getVelocityCountThreshold()) {
            return FraudResult.positive(REASON);
        }

        return FraudResult.negative();
    }
}
