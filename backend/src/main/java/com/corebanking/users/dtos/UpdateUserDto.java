package com.corebanking.users.dtos;

import com.corebanking.users.UserRole;
import com.corebanking.users.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserDto {
    private String passwordHash;
    private Long customerId;
    private UserRole role;
    private UserStatus status;
}
