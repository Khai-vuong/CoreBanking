package com.corebanking.customers.dtos;

import com.corebanking.customers.CustomerType;

public record CustomerResponse(Long id, String name, String email, String phone, String location,
                               CustomerType customerType) {
}
