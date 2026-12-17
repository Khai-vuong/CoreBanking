package com.corebanking.basicstatistics.dtos;

import lombok.Builder;

@Builder
public record LocationStatisticResponse(
        String location,
        long customerCount) {
}
