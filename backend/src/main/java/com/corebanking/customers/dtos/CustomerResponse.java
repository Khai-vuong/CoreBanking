package com.corebanking.customers.dtos;

import java.time.Instant;

import com.corebanking.customers.CustomerType;
import lombok.Builder;

@Builder
public record CustomerResponse(
        Long id,
        String name,
        String email,
        String phone,
        String location,
        Instant createdAt,
        CustomerType customerType) {
}
