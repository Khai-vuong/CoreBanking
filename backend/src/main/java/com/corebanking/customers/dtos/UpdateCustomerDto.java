package com.corebanking.customers.dtos;

import com.corebanking.customers.CustomerType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCustomerDto {
    private String name;

    private String email;

    private String phone;

    private String location;

    private CustomerType customerType;
}
