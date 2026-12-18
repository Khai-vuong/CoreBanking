package com.corebanking.scheduling;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface ScheduledPaymentRepository extends JpaRepository<ScheduledPayment, Long> {
    Page<ScheduledPayment> findAllByCustomerId(Long customerId, Pageable pageable);

    Optional<ScheduledPayment> findByIdAndCustomerId(Long id, Long customerId);

    @Query("select payment from ScheduledPayment payment "
            + "where payment.status = com.corebanking.scheduling.ScheduledPaymentStatus.ACTIVE "
            + "and payment.nextExecutionAt <= :now "
            + "order by payment.nextExecutionAt asc")
    List<ScheduledPayment> findDuePayments(
            @Param("now") Instant now,
            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select payment from ScheduledPayment payment where payment.id = :id")
    Optional<ScheduledPayment> findByIdForUpdate(@Param("id") Long id);
}
