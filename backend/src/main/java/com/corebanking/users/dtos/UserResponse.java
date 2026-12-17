package com.corebanking.users.dtos;

import com.corebanking.users.UserRole;
import com.corebanking.users.UserStatus;
import lombok.Builder;

@Builder
public record UserResponse(Long id, String username, Long customerId, UserRole role, UserStatus status) {
}
