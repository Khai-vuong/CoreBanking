package com.corebanking.customers;

import com.corebanking.auth.OwnershipService;
import com.corebanking.customers.dtos.CreateCustomerDto;
import com.corebanking.customers.dtos.CustomerResponse;
import com.corebanking.customers.dtos.UpdateCustomerContactDto;
import com.corebanking.customers.dtos.UpdateCustomerDto;
import com.corebanking.shared.ResourceNotFoundException;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final OwnershipService ownershipService;

    public CustomerService(
            CustomerRepository customerRepository,
            OwnershipService ownershipService) {
        this.customerRepository = customerRepository;
        this.ownershipService = ownershipService;
    }

    public CustomerResponse create(CreateCustomerDto dto) {
        Customer customer = Customer.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .location(dto.getLocation())
                .createdAt(Instant.now())
                .customerType(
                        dto.getCustomerType() == null
                                ? CustomerType.PERSONAL
                                : dto.getCustomerType())
                .build();

        return toResponse(customerRepository.save(customer));
    }

    public CustomerResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    public CustomerResponse getCurrentCustomer(Authentication authentication) {
        return toResponse(ownershipService.getCurrentCustomer(authentication));
    }

    public Page<CustomerResponse> getBulk(Pageable pageable) {
        return customerRepository.findAll(pageable).map(this::toResponse);
    }

    public CustomerResponse update(Long id, UpdateCustomerDto dto) {
        Customer customer = findEntity(id);
        if (dto.getName() != null) {
            customer.setName(dto.getName());
        }
        if (dto.getEmail() != null) {
            customer.setEmail(dto.getEmail());
        }
        if (dto.getPhone() != null) {
            customer.setPhone(dto.getPhone());
        }
        if (dto.getLocation() != null) {
            customer.setLocation(dto.getLocation());
        }
        if (dto.getCustomerType() != null) {
            customer.setCustomerType(dto.getCustomerType());
        }

        return toResponse(customerRepository.save(customer));
    }

    public void delete(Long id) {
        customerRepository.delete(findEntity(id));
    }

    public CustomerResponse updateCurrentContact(
            Authentication authentication,
            UpdateCustomerContactDto dto) {
        Customer customer = ownershipService.getCurrentCustomer(authentication);

        if (dto.getEmail() != null) {
            customer.setEmail(dto.getEmail());
        }
        if (dto.getPhone() != null) {
            customer.setPhone(dto.getPhone());
        }

        return toResponse(customerRepository.save(customer));
    }

    private Customer findEntity(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
    }

    private CustomerResponse toResponse(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getId())
                .name(customer.getName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .location(customer.getLocation())
                .createdAt(customer.getCreatedAt())
                .customerType(customer.getCustomerType())
                .build();
    }
}
