package com.corebanking.customers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.corebanking.auth.OwnershipService;
import com.corebanking.caching.CustomerProfileCacheService;
import com.corebanking.customers.dtos.CreateCustomerDto;
import com.corebanking.customers.dtos.UpdateCustomerDto;
import com.corebanking.shared.ResourceNotFoundException;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {
    @Mock private CustomerRepository customerRepository;
    @Mock private OwnershipService ownershipService;
    @Mock private CustomerProfileCacheService cacheService;
    @Mock private Authentication authentication;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void create_shouldDefaultCustomerTypeToPersonal() {
        CreateCustomerDto dto = CreateCustomerDto.builder()
                .name("Nguyen Van A")
                .email("a@example.com")
                .build();
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer customer = invocation.getArgument(0);
            customer.setId(8L);
            return customer;
        });

        var response = customerService.create(dto);

        assertThat(response.id()).isEqualTo(8L);
        assertThat(response.customerType()).isEqualTo(CustomerType.PERSONAL);
        assertThat(response.createdAt()).isNotNull();
    }

    @Test
    void getById_shouldLoadThroughCache() {
        var expected = com.corebanking.customers.dtos.CustomerResponse.builder()
                .id(8L)
                .name("Nguyen Van A")
                .build();
        when(cacheService.getById(8L)).thenReturn(expected);

        var response = customerService.getById(8L);

        assertThat(response).isEqualTo(expected);
        verify(cacheService).getById(8L);
    }

    @Test
    void update_shouldEvictCacheAfterSaving() {
        Customer customer = Customer.builder()
                .id(8L)
                .name("Old Name")
                .email("old@example.com")
                .createdAt(Instant.parse("2026-12-01T00:00:00Z"))
                .customerType(CustomerType.PERSONAL)
                .build();
        when(customerRepository.findById(8L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(customer)).thenReturn(customer);

        var response = customerService.update(
                8L,
                UpdateCustomerDto.builder().name("New Name").build());

        assertThat(response.name()).isEqualTo("New Name");
        verify(cacheService).evict(8L);
    }

    @Test
    void update_shouldRejectUnknownCustomer() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.update(
                99L,
                UpdateCustomerDto.builder().name("Unknown").build()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Customer not found: 99");
    }

    @Test
    void getCurrentCustomer_shouldLoadOwnedProfileThroughCache() {
        Customer customer = Customer.builder().id(8L).build();
        var expected = com.corebanking.customers.dtos.CustomerResponse.builder()
                .id(8L)
                .name("Nguyen Van A")
                .build();
        when(ownershipService.getCurrentCustomer(authentication)).thenReturn(customer);
        when(cacheService.getById(8L)).thenReturn(expected);

        var response = customerService.getCurrentCustomer(authentication);

        assertThat(response).isEqualTo(expected);
        verify(cacheService).getById(8L);
    }

    @Test
    void updateCurrentContact_shouldSaveAndEvictOwnedCustomerCache() {
        Customer customer = Customer.builder()
                .id(8L)
                .email("old@example.com")
                .phone("0900000000")
                .customerType(CustomerType.PERSONAL)
                .build();
        when(ownershipService.getCurrentCustomer(authentication)).thenReturn(customer);
        when(customerRepository.save(customer)).thenReturn(customer);

        var response = customerService.updateCurrentContact(
                authentication,
                com.corebanking.customers.dtos.UpdateCustomerContactDto.builder()
                        .email("new@example.com")
                        .phone("0900000099")
                        .build());

        assertThat(response.email()).isEqualTo("new@example.com");
        assertThat(response.phone()).isEqualTo("0900000099");
        verify(cacheService).evict(8L);
    }
}
