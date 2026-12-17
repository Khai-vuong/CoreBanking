package com.corebanking.users;

import com.corebanking.users.dtos.CreateUserDto;
import com.corebanking.users.dtos.UpdateUserDto;
import com.corebanking.users.dtos.UserResponse;
import com.corebanking.shared.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse create(CreateUserDto dto) {
        User user = User.builder()
                .username(dto.getUsername())
                .passwordHash(dto.getPasswordHash())
                .customerId(dto.getCustomerId())
                .role(dto.getRole() == null ? UserRole.CUSTOMER : dto.getRole())
                .status(dto.getStatus() == null ? UserStatus.ACTIVE : dto.getStatus())
                .build();

        return toResponse(userRepository.save(user));
    }

    public UserResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    public Page<UserResponse> getBulk(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::toResponse);
    }

    public UserResponse update(Long id, UpdateUserDto dto) {
        User user = findEntity(id);
        if (dto.getPasswordHash() != null)
            user.setPasswordHash(dto.getPasswordHash());
        if (dto.getCustomerId() != null)
            user.setCustomerId(dto.getCustomerId());
        if (dto.getRole() != null)
            user.setRole(dto.getRole());
        if (dto.getStatus() != null)
            user.setStatus(dto.getStatus());
        return toResponse(userRepository.save(user));
    }

    public void delete(Long id) {
        userRepository.delete(findEntity(id));
    }

    // private helpers
    // Find entity already has null exception handling
    private User findEntity(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    private UserResponse toResponse(User u) {
        return UserResponse.builder()
                .id(u.getId())
                .username(u.getUsername())
                .customerId(u.getCustomerId())
                .role(u.getRole())
                .status(u.getStatus())
                .build();
    }
}
