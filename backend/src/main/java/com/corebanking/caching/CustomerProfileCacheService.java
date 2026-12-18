package com.corebanking.caching;

import com.corebanking.customers.Customer;
import com.corebanking.customers.CustomerRepository;
import com.corebanking.customers.dtos.CustomerResponse;
import com.corebanking.shared.ResourceNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class CustomerProfileCacheService {
    private final CustomerRepository customerRepository;

    public CustomerProfileCacheService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Cacheable(
            cacheNames = CacheConfig.CUSTOMER_PROFILES_CACHE,
            key = "#id")
    public CustomerResponse getById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found: " + id));

        return _toResponse(customer);
    }

    @CacheEvict(
            cacheNames = CacheConfig.CUSTOMER_PROFILES_CACHE,
            key = "#id")
    public void evict(Long id) {
        // The cache entry is removed after customer data changes.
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
