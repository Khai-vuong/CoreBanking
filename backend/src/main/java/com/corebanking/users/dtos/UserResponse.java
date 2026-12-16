package com.corebanking.users.dtos;

import com.corebanking.users.UserRole;
import com.corebanking.users.UserStatus;

public record UserResponse(Long id, String username, Long customerId, UserRole role, UserStatus status) {
}
