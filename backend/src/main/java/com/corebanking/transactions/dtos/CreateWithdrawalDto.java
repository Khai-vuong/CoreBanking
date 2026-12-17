package com.corebanking.transactions.dtos;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateWithdrawalDto {
    @NotNull
    private Long accountId;

    @NotNull
    @Positive
    private BigDecimal amount;

    private BigDecimal transactionFee;
    private String transactionLocation;
}
