package com.corebanking.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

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
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {
    @Mock private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    void loadUserByUsername_shouldMapRoleAndActiveStatus() {
        User user = User.builder()
                .username("staff")
                .passwordHash("encoded")
                .role(UserRole.STAFF)
                .status(UserStatus.ACTIVE)
                .build();
        when(userRepository.findByUsername("staff")).thenReturn(Optional.of(user));

        var details = userDetailsService.loadUserByUsername("staff");

        assertThat(details.getUsername()).isEqualTo("staff");
        assertThat(details.getPassword()).isEqualTo("encoded");
        assertThat(details.getAuthorities())
                .extracting(authority -> authority.getAuthority())
                .containsExactly("ROLE_STAFF");
        assertThat(details.isEnabled()).isTrue();
    }

    @Test
    void loadUserByUsername_shouldDisableInactiveUser() {
        User user = User.builder()
                .username("locked")
                .passwordHash("encoded")
                .role(UserRole.CUSTOMER)
                .status(UserStatus.LOCKED)
                .build();
        when(userRepository.findByUsername("locked")).thenReturn(Optional.of(user));

        var details = userDetailsService.loadUserByUsername("locked");

        assertThat(details.isEnabled()).isFalse();
    }

    @Test
    void loadUserByUsername_shouldRejectUnknownUser() {
        when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("missing"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found: missing");
    }
}
