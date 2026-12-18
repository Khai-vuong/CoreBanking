package com.corebanking.scheduling;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "scheduled_payments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduledPayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;
    private Long sourceAccountId;
    private Long destinationAccountId;
    private BigDecimal amount;
    private BigDecimal transactionFee;
    private String transactionLocation;
    private String cronExpression;
    private Instant nextExecutionAt;
    private Instant lastExecutedAt;

    @Enumerated(EnumType.STRING)
    private ScheduledPaymentStatus status;

    private String failureReason;
    private Instant createdAt;
    private Instant updatedAt;
}
