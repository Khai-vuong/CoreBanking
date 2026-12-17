package com.corebanking.basicstatistics.dtos;

import com.corebanking.accounts.AccountTier;
import lombok.Builder;

@Builder
public record TierStatisticResponse(
        AccountTier tier,
        long accountCount,
        long transactionCount) {
}
