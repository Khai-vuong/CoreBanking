package com.corebanking.security.FraudRules;

import com.corebanking.security.FraudDetectionConfig;
import com.corebanking.transactions.Transaction;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class BigNumberFraudRule implements iFraudRule {
    private static final String REASON =
            "LARGE_TRANSACTION: amount exceeds the configured fraud threshold";

    private final FraudDetectionConfig config;

    public BigNumberFraudRule(FraudDetectionConfig config) {
        this.config = config;
    }

    @Override
    public FraudResult evaluate(Transaction transaction) {
        BigDecimal amount = transaction.getAmount();
        if (amount != null
                && amount.compareTo(config.getLargeTransactionThreshold()) >= 0) {
            return FraudResult.positive(REASON);
        }

        return FraudResult.negative();
    }
}
