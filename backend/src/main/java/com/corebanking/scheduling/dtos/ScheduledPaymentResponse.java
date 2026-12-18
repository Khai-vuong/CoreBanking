package com.corebanking.scheduling.dtos;

import java.math.BigDecimal;
import java.time.Instant;

import com.corebanking.scheduling.ScheduledPaymentStatus;
import lombok.Builder;

@Builder
public record ScheduledPaymentResponse(
        Long id,
        Long customerId,
        Long sourceAccountId,
        Long destinationAccountId,
        BigDecimal amount,
        BigDecimal transactionFee,
        String transactionLocation,
        String cronExpression,
        Instant nextExecutionAt,
        Instant lastExecutedAt,
        ScheduledPaymentStatus status,
        String failureReason,
        Instant createdAt,
        Instant updatedAt) {
}
