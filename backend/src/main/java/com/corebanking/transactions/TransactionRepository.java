package com.corebanking.transactions;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    @Query("select transaction.tierAtTransaction, count(transaction) "
            + "from Transaction transaction group by transaction.tierAtTransaction")
    List<Object[]> countTransactionsGroupedByTier();
}
