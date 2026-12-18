package com.corebanking.transactions.dtos;

import java.math.BigDecimal;

import com.corebanking.transactions.TransactionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateTransactionDto {
    @NotBlank
    @Size(max = 100)
    private String idempotencyKey;

    @NotNull
    private TransactionType transactionType;

    private Long sourceAccountId;
    private Long destinationAccountId;

    @NotNull
    @Positive
    private BigDecimal amount;

    private BigDecimal transactionFee;
    private String transactionLocation;
}
