package com.corebanking.auth;

import com.corebanking.customers.Customer;
import com.corebanking.customers.CustomerRepository;
import com.corebanking.shared.ForbiddenException;
import com.corebanking.users.User;
import com.corebanking.users.UserRepository;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class OwnershipService {
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;

    public OwnershipService(
            UserRepository userRepository,
            CustomerRepository customerRepository) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
    }

    public User getCurrentUser(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null) {
            throw new ForbiddenException("Authentication is required");
        }

        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ForbiddenException("Current user was not found"));
    }

    public Customer getCurrentCustomer(Authentication authentication) {
        User user = getCurrentUser(authentication);

        if (user.getCustomerId() == null) {
            throw new ForbiddenException("Current user is not linked to a customer");
        }

        return customerRepository.findById(user.getCustomerId())
                .orElseThrow(() -> new ForbiddenException("Customer ownership was not found"));
    }

    public boolean ownsCustomer(Authentication authentication, Long customerId) {
        User user = getCurrentUser(authentication);
        return customerId != null && customerId.equals(user.getCustomerId());
    }
}
