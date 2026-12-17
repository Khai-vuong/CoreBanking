package com.corebanking.users.dtos;

import com.corebanking.users.UserRole;
import com.corebanking.users.UserStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserDto {
    @NotBlank private String username;
    @NotBlank private String passwordHash;
    private Long customerId;
    private UserRole role;
    private UserStatus status;
}
