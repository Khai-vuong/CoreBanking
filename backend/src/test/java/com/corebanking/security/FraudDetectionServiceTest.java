package com.corebanking.security;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.corebanking.security.FraudRules.FraudResult;
import com.corebanking.security.FraudRules.iFraudRule;
import com.corebanking.transactions.Transaction;
import com.corebanking.transactions.TransactionStatus;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FraudDetectionServiceTest {
    private static final Instant TRANSACTION_TIME = Instant.parse("2026-12-18T10:00:00Z");

    @Mock
    private AlertService alertService;

    @Mock
    private iFraudRule positiveRule;

    @Mock
    private iFraudRule negativeRule;

    private FraudDetectionService fraudDetectionService;

    @BeforeEach
    void setUp() {
        fraudDetectionService = new FraudDetectionService(
                alertService,
                List.of(positiveRule, negativeRule));
    }

    @Test
    void createsOneAlertForEachPositiveRule() {
        Transaction transaction = _transaction();
        org.mockito.Mockito.when(positiveRule.isAutomatic()).thenReturn(true);
        org.mockito.Mockito.when(negativeRule.isAutomatic()).thenReturn(true);
        org.mockito.Mockito.when(positiveRule.evaluate(transaction))
                .thenReturn(FraudResult.positive("RULE_ONE"));
        org.mockito.Mockito.when(negativeRule.evaluate(transaction))
                .thenReturn(FraudResult.negative());

        fraudDetectionService.analyze(transaction);

        verify(alertService).createAlert(
                eq(42L),
                eq("RULE_ONE"));
    }

    @Test
    void doesNotAnalyzeFailedTransaction() {
        Transaction transaction = _transaction();
        transaction.setStatus(TransactionStatus.FAIL);

        fraudDetectionService.analyze(transaction);

        verify(alertService, never()).createAlert(any(), anyString());
    }

    private Transaction _transaction() {
        return Transaction.builder()
                .id(42L)
                .status(TransactionStatus.SUCCESS)
                .transactionTime(TRANSACTION_TIME)
                .build();
    }
}
