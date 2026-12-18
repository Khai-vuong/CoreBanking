package com.corebanking.security;

import com.corebanking.security.FraudRules.FraudResult;
import com.corebanking.security.FraudRules.iFraudRule;
import com.corebanking.transactions.Transaction;
import com.corebanking.transactions.TransactionStatus;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class FraudDetectionService {
    private final AlertService alertService;
    private final List<iFraudRule> fraudRules;

    public FraudDetectionService(
            AlertService alertService,
            List<iFraudRule> fraudRules) {
        this.alertService = alertService;
        this.fraudRules = fraudRules;
    }

    public void analyze(Transaction transaction) {
        if (transaction.getStatus() != TransactionStatus.SUCCESS) {
            return;
        }

        for (iFraudRule fraudRule : fraudRules) {
            if (!fraudRule.isAutomatic()) {
                continue;
            }

            FraudResult result = fraudRule.evaluate(transaction);
            if (result.positive()) {
                alertService.createAlert(transaction.getId(), result.reason());
            }
        }
    }
}
