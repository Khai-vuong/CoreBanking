package com.corebanking.security;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    @Query("select alert from Alert alert "
            + "join Transaction transaction on transaction.id = alert.transactionId "
            + "where (:accountId is null "
            + "or transaction.sourceAccountId = :accountId "
            + "or transaction.destinationAccountId = :accountId) "
            + "and (:status is null or alert.status = :status)")
    Page<Alert> search(
            @Param("accountId") Long accountId,
            @Param("status") AlertStatus status,
            Pageable pageable);

    boolean existsByTransactionIdAndReason(Long transactionId, String reason);
}
