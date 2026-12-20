package com.corebanking.caching;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.corebanking.customers.Customer;
import com.corebanking.customers.CustomerRepository;
import com.corebanking.customers.CustomerType;
import com.corebanking.shared.ResourceNotFoundException;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CustomerProfileCacheServiceTest {
    @Mock private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerProfileCacheService cacheService;

    @Test
    void getById_shouldMapCustomerToProfileResponse() {
        Customer customer = Customer.builder()
                .id(8L)
                .name("Nguyen Van A")
                .email("a@example.com")
                .createdAt(Instant.parse("2026-12-01T00:00:00Z"))
                .customerType(CustomerType.PERSONAL)
                .build();
        when(customerRepository.findById(8L)).thenReturn(Optional.of(customer));

        var response = cacheService.getById(8L);

        assertThat(response.id()).isEqualTo(8L);
        assertThat(response.name()).isEqualTo("Nguyen Van A");
        assertThat(response.email()).isEqualTo("a@example.com");
    }

    @Test
    void getById_shouldRejectUnknownCustomer() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cacheService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Customer not found: 99");
    }
}
