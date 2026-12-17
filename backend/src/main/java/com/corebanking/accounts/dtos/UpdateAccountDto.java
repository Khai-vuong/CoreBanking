package com.corebanking.accounts.dtos;

import java.math.BigDecimal;

import com.corebanking.accounts.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Size;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAccountDto {
    private BigDecimal transactionLimit;

    private AccountStatus status;

    @Size(max = 500)
    private String reason;
}
