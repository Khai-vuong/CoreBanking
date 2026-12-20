package com.corebanking.users;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.corebanking.auth.OwnershipService;
import com.corebanking.shared.ResourceNotFoundException;
import com.corebanking.users.dtos.ChangePasswordRequest;
import com.corebanking.users.dtos.CreateUserDto;
import com.corebanking.users.dtos.UpdateUserDto;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private OwnershipService ownershipService;
    @Mock private Authentication authentication;

    @InjectMocks
    private UserService userService;

    @Test
    void create_shouldApplyCustomerAndActiveDefaults() {
        CreateUserDto dto = CreateUserDto.builder()
                .username("customer01")
                .passwordHash("encoded-password")
                .customerId(8L)
                .build();
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(10L);
            return user;
        });

        var response = userService.create(dto);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.role()).isEqualTo(UserRole.CUSTOMER);
        assertThat(response.status()).isEqualTo(UserStatus.ACTIVE);
    }

    @Test
    void getById_shouldRejectUnknownUser() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("User not found: 99");
    }

    @Test
    void update_shouldChangeOnlyProvidedFields() {
        User user = User.builder()
                .id(1L)
                .username("staff")
                .passwordHash("old")
                .customerId(5L)
                .role(UserRole.STAFF)
                .status(UserStatus.ACTIVE)
                .build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        var response = userService.update(
                1L,
                UpdateUserDto.builder().status(UserStatus.LOCKED).build());

        assertThat(response.role()).isEqualTo(UserRole.STAFF);
        assertThat(response.status()).isEqualTo(UserStatus.LOCKED);
        assertThat(user.getPasswordHash()).isEqualTo("old");
    }

    @Test
    void changePassword_shouldRejectWrongCurrentPassword() {
        User user = User.builder().id(1L).passwordHash("encoded-old").build();
        when(ownershipService.getCurrentUser(authentication)).thenReturn(user);
        when(passwordEncoder.matches("wrong", "encoded-old")).thenReturn(false);

        assertThatThrownBy(() -> userService.changePassword(
                authentication,
                ChangePasswordRequest.builder()
                        .currentPassword("wrong")
                        .newPassword("NewPassword123!")
                        .build()))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void changePassword_shouldEncodeAndSaveNewPassword() {
        User user = User.builder().id(1L).passwordHash("encoded-old").build();
        when(ownershipService.getCurrentUser(authentication)).thenReturn(user);
        when(passwordEncoder.matches("old", "encoded-old")).thenReturn(true);
        when(passwordEncoder.encode("NewPassword123!")).thenReturn("encoded-new");

        userService.changePassword(
                authentication,
                ChangePasswordRequest.builder()
                        .currentPassword("old")
                        .newPassword("NewPassword123!")
                        .build());

        assertThat(user.getPasswordHash()).isEqualTo("encoded-new");
        verify(userRepository).save(user);
    }

    @Test
    void getCurrentUser_shouldReturnUserFromOwnershipService() {
        User user = User.builder()
                .id(1L)
                .username("customer01")
                .role(UserRole.CUSTOMER)
                .status(UserStatus.ACTIVE)
                .build();
        when(ownershipService.getCurrentUser(authentication)).thenReturn(user);

        var response = userService.getCurrentUser(authentication);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.username()).isEqualTo("customer01");
        assertThat(response.role()).isEqualTo(UserRole.CUSTOMER);
    }
}
