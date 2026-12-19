package com.corebanking.security;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.corebanking.transactions.Transaction;
import com.corebanking.transactions.TransactionCompletedEvent;
import com.corebanking.transactions.TransactionRepository;

@Component
public class FraudDetectionEventListener {
    private final FraudDetectionService fraudDetectionService;
    private final TransactionRepository transactionRepository;

    public FraudDetectionEventListener(
            FraudDetectionService fraudDetectionService,
            TransactionRepository transactionRepository) {
        this.fraudDetectionService = fraudDetectionService;
        this.transactionRepository = transactionRepository;
    }

    @Async("fraudDetectionExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(TransactionCompletedEvent event) {
        transactionRepository.findById(event.transactionId())
                .ifPresent(fraudDetectionService::analyze);
    }
}
