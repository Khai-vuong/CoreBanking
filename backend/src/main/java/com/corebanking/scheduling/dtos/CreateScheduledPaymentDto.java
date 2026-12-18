package com.corebanking.scheduling.dtos;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateScheduledPaymentDto {
    @NotNull
    private Long sourceAccountId;

    @NotNull
    private Long destinationAccountId;

    @NotNull
    @Positive
    private BigDecimal amount;

    private BigDecimal transactionFee;
    private String transactionLocation;

    @NotBlank
    @Size(max = 100)
    private String cronExpression;
    // second minute hour day-of-month month day-of-week
    // Example: 0 30 18 * * MON-FRI
}
