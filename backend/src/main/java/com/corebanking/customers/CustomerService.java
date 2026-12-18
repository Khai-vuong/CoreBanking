package com.corebanking.customers;

import com.corebanking.auth.OwnershipService;
import com.corebanking.caching.CustomerProfileCacheService;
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
    private final CustomerProfileCacheService customerProfileCacheService;

    public CustomerService(
            CustomerRepository customerRepository,
            OwnershipService ownershipService,
            CustomerProfileCacheService customerProfileCacheService) {
        this.customerRepository = customerRepository;
        this.ownershipService = ownershipService;
        this.customerProfileCacheService = customerProfileCacheService;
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

        return _toResponse(customerRepository.save(customer));
    }

    public CustomerResponse getById(Long id) {
        return customerProfileCacheService.getById(id);
    }

    public CustomerResponse getCurrentCustomer(Authentication authentication) {
        Customer customer = ownershipService.getCurrentCustomer(authentication);
        return customerProfileCacheService.getById(customer.getId());
    }

    public Page<CustomerResponse> getBulk(Pageable pageable) {
        return customerRepository.findAll(pageable).map(this::_toResponse);
    }

    public CustomerResponse update(Long id, UpdateCustomerDto dto) {
        Customer customer = _findEntity(id);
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

        CustomerResponse response = _toResponse(customerRepository.save(customer));
        customerProfileCacheService.evict(id);
        return response;
    }

    public void delete(Long id) {
        customerRepository.delete(_findEntity(id));
        customerProfileCacheService.evict(id);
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

        CustomerResponse response = _toResponse(customerRepository.save(customer));
        customerProfileCacheService.evict(customer.getId());
        return response;
    }

    private Customer _findEntity(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
    }

    private CustomerResponse _toResponse(Customer customer) {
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
