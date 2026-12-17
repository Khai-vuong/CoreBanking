package com.corebanking.accounts.dtos;

import java.math.BigDecimal;

import com.corebanking.accounts.AccountStatus;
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
public class CreateAccountDto {
    @NotNull
    private Long customerId;

    @Positive
    private BigDecimal balance;

    @NotNull
    @Positive
    private BigDecimal transactionLimit;

    private AccountStatus status;
}
