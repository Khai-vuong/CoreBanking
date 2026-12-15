package com.corebanking.customers.dtos;

public record CustomerResponse(Long id, String name, String email, String phone, String location) {
}
