package com.corebanking.security;

import com.corebanking.transactions.Transaction;
import com.corebanking.transactions.TransactionStatus;
import java.time.Instant;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface FraudDetectionRepository extends Repository<Transaction, Long> {
    @Query("select count(transaction) from Transaction transaction "
            + "where transaction.sourceAccountId = :sourceAccountId "
            + "and transaction.status = :status "
            + "and transaction.transactionTime >= :fromTime "
            + "and transaction.transactionTime <= :toTime")
    long countSuccessfulSourceTransactions(
            @Param("sourceAccountId") Long sourceAccountId,
            @Param("status") TransactionStatus status,
            @Param("fromTime") Instant fromTime,
            @Param("toTime") Instant toTime);
}
