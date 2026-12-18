package com.corebanking.transactions;

import java.util.List;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, Long>, TransactionRepositoryCustom {
    boolean existsByIdempotencyKey(String idempotencyKey);

    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);

    @Query("select transaction from Transaction transaction "
            + "where transaction.sourceAccountId in :accountIds "
            + "or transaction.destinationAccountId in :accountIds")
    Page<Transaction> findAllByAccountIds(
            @Param("accountIds") Collection<Long> accountIds,
            Pageable pageable);
    @Query("select count(transaction) from Transaction transaction "
            + "where transaction.status = com.corebanking.transactions.TransactionStatus.SUCCESS "
            + "and transaction.transactionTime >= :fromTime "
            + "and transaction.transactionTime < :toTime "
            + "and (transaction.sourceAccountId in :accountIds "
            + "or transaction.destinationAccountId in :accountIds)")
    long countSuccessfulForAccounts(
            @Param("accountIds") Collection<Long> accountIds,
            @Param("fromTime") Instant fromTime,
            @Param("toTime") Instant toTime);

    @Query("select coalesce(sum(transaction.amount), 0) from Transaction transaction "
            + "where transaction.status = com.corebanking.transactions.TransactionStatus.SUCCESS "
            + "and transaction.transactionTime >= :fromTime "
            + "and transaction.transactionTime < :toTime "
            + "and (transaction.sourceAccountId in :accountIds "
            + "or transaction.destinationAccountId in :accountIds)")
    BigDecimal sumSuccessfulAmountForAccounts(
            @Param("accountIds") Collection<Long> accountIds,
            @Param("fromTime") Instant fromTime,
            @Param("toTime") Instant toTime);

    @Query("select transaction.tierAtTransaction, count(transaction) "
            + "from Transaction transaction group by transaction.tierAtTransaction")
    List<Object[]> countTransactionsGroupedByTier();
}
