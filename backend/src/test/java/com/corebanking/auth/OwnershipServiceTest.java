package com.corebanking.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.corebanking.customers.Customer;
import com.corebanking.customers.CustomerRepository;
import com.corebanking.shared.ForbiddenException;
import com.corebanking.users.User;
import com.corebanking.users.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
class OwnershipServiceTest {
    @Mock private UserRepository userRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private Authentication authentication;

    @InjectMocks
    private OwnershipService ownershipService;

    @Test
    void getCurrentCustomer_shouldResolveLinkedCustomer() {
        User user = User.builder().username("customer01").customerId(8L).build();
        Customer customer = Customer.builder().id(8L).name("Nguyen Van A").build();
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("customer01");
        when(userRepository.findByUsername("customer01")).thenReturn(Optional.of(user));
        when(customerRepository.findById(8L)).thenReturn(Optional.of(customer));

        assertThat(ownershipService.getCurrentCustomer(authentication)).isEqualTo(customer);
    }

    @Test
    void getCurrentUser_shouldRejectMissingAuthentication() {
        assertThatThrownBy(() -> ownershipService.getCurrentUser(null))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("Authentication is required");
    }

    @Test
    void ownsCustomer_shouldCompareAuthenticatedCustomerId() {
        User user = User.builder().username("customer01").customerId(8L).build();
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("customer01");
        when(userRepository.findByUsername("customer01")).thenReturn(Optional.of(user));

        assertThat(ownershipService.ownsCustomer(authentication, 8L)).isTrue();
        assertThat(ownershipService.ownsCustomer(authentication, 9L)).isFalse();
        assertThat(ownershipService.ownsCustomer(authentication, null)).isFalse();
    }
}
