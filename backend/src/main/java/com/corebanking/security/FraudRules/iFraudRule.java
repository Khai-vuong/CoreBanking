package com.corebanking.security.FraudRules;

import com.corebanking.transactions.Transaction;

public interface iFraudRule {
    FraudResult evaluate(Transaction transaction);

    default boolean isAutomatic() {
        return true;
    }
}
