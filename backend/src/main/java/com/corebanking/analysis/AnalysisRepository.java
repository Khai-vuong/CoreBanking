package com.corebanking.analysis;

import com.corebanking.transactions.Transaction;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface AnalysisRepository extends Repository<Transaction, Long> {
    @Query(value = """
            SELECT date_trunc(:period, transaction_time AT TIME ZONE 'UTC')::date AS period_start,
                   COALESCE(SUM(amount), 0) AS total_volume,
                   MAX(amount) AS maximum_amount,
                   MIN(amount) AS minimum_amount,
                   AVG(amount) AS average_amount,
                   COALESCE(SUM(amount) FILTER (WHERE transaction_type = 'DEPOSIT'), 0) AS deposit_volume,
                   COALESCE(SUM(amount) FILTER (WHERE transaction_type = 'TRANSFER'), 0) AS transfer_volume,
                   COALESCE(SUM(amount) FILTER (WHERE transaction_type = 'WITHDRAWAL'), 0) AS withdrawal_volume
            FROM transactions
            WHERE status = 'SUCCESS'
              AND transaction_time >= :fromTime
              AND transaction_time < :toTime
            GROUP BY period_start
            ORDER BY period_start
            """, nativeQuery = true)
    List<TransactionAnalysisRow> findSuccessfulTransactionAggregates(
            @Param("period") String period,
            @Param("fromTime") Instant fromTime,
            @Param("toTime") Instant toTime);
}
