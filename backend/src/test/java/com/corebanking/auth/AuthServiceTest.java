package com.corebanking.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.corebanking.auth.dtos.AuthResponse;
import com.corebanking.auth.dtos.LoginRequest;
import com.corebanking.auth.dtos.RegisterRequest;
import com.corebanking.users.User;
import com.corebanking.users.UserRepository;
import com.corebanking.users.UserRole;
import com.corebanking.users.UserStatus;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock private AuthenticationManager authenticationManager;
    @Mock private CustomUserDetailsService userDetailsService;
    @Mock private JwtService jwtService;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private UserRepository userRepository;
    @Mock private Authentication authentication;
    @Mock private UserDetails userDetails;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_shouldCreateActiveCustomerAndReturnToken() {
        RegisterRequest request = RegisterRequest.builder()
                .username("customer01")
                .password("Password123!")
                .customerId(8L)
                .build();
        User savedUser = User.builder()
                .id(10L)
                .username("customer01")
                .passwordHash("encoded-password")
                .customerId(8L)
                .role(UserRole.CUSTOMER)
                .status(UserStatus.ACTIVE)
                .build();
        when(userRepository.existsByUsername("customer01")).thenReturn(false);
        when(passwordEncoder.encode("Password123!")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(userDetailsService.loadUserByUsername("customer01")).thenReturn(userDetails);
        when(jwtService.generateToken(userDetails)).thenReturn("jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(3600000L);

        AuthResponse response = authService.register(request);

        assertThat(response.accessToken()).isEqualTo("jwt-token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.userId()).isEqualTo(10L);
        assertThat(response.role()).isEqualTo("CUSTOMER");
        verify(passwordEncoder).encode("Password123!");
    }

    @Test
    void register_shouldRejectDuplicateUsername() {
        RegisterRequest request = RegisterRequest.builder()
                .username("existing")
                .password("Password123!")
                .build();
        when(userRepository.existsByUsername("existing")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Username already exists");
    }

    @Test
    void login_shouldAuthenticateAndReturnUserRole() {
        LoginRequest request = LoginRequest.builder()
                .username("admin")
                .password("Password123!")
                .build();
        User user = User.builder()
                .id(1L)
                .username("admin")
                .role(UserRole.ADMIN)
                .status(UserStatus.ACTIVE)
                .build();
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("admin");
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(userDetails)).thenReturn("admin-token");
        when(jwtService.getExpirationMs()).thenReturn(3600000L);

        AuthResponse response = authService.login(request);

        assertThat(response.accessToken()).isEqualTo("admin-token");
        assertThat(response.username()).isEqualTo("admin");
        assertThat(response.role()).isEqualTo("ADMIN");
    }

    @Test
    void login_shouldPropagateAuthenticationFailure() {
        LoginRequest request = LoginRequest.builder()
                .username("admin")
                .password("wrong-password")
                .build();
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void login_shouldRejectAuthenticatedPrincipalMissingFromRepository() {
        LoginRequest request = LoginRequest.builder()
                .username("admin")
                .password("Password123!")
                .build();
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("admin");
        when(userRepository.findByUsername("admin")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User not found");
    }
}
