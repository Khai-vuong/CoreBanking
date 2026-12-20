package com.corebanking.auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

class JwtServiceTest {
    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(
                "test-secret-key-that-is-long-enough-for-hs256",
                3600000L);
        userDetails = User.withUsername("customer01")
                .password("encoded")
                .roles("CUSTOMER")
                .build();
    }

    @Test
    void generateToken_shouldContainUsernameAndBeValid() {
        String token = jwtService.generateToken(userDetails);

        assertThat(jwtService.extractUsername(token)).isEqualTo("customer01");
        assertThat(jwtService.isTokenValid(token, userDetails)).isTrue();
        assertThat(jwtService.getExpirationMs()).isEqualTo(3600000L);
    }

    @Test
    void token_shouldNotBeValidForAnotherUser() {
        String token = jwtService.generateToken(userDetails);
        UserDetails anotherUser = User.withUsername("staff")
                .password("encoded")
                .roles("STAFF")
                .build();

        assertThat(jwtService.isTokenValid(token, anotherUser)).isFalse();
    }
}
