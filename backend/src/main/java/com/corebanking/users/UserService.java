package com.corebanking.users;

import com.corebanking.auth.OwnershipService;
import com.corebanking.users.dtos.CreateUserDto;
import com.corebanking.users.dtos.ChangePasswordRequest;
import com.corebanking.users.dtos.UpdateUserDto;
import com.corebanking.users.dtos.UserResponse;
import com.corebanking.shared.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OwnershipService ownershipService;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            OwnershipService ownershipService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.ownershipService = ownershipService;
    }

    public UserResponse create(CreateUserDto dto) {
        User user = User.builder()
                .username(dto.getUsername())
                .passwordHash(dto.getPasswordHash())
                .customerId(dto.getCustomerId())
                .role(dto.getRole() == null ? UserRole.CUSTOMER : dto.getRole())
                .status(dto.getStatus() == null ? UserStatus.ACTIVE : dto.getStatus())
                .build();

        return _toResponse(userRepository.save(user));
    }

    public UserResponse getById(Long id) {
        return _toResponse(_findEntity(id));
    }

    public UserResponse getCurrentUser(Authentication authentication) {
        return _toResponse(ownershipService.getCurrentUser(authentication));
    }

    public Page<UserResponse> getBulk(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::_toResponse);
    }

    public UserResponse update(Long id, UpdateUserDto dto) {
        User user = _findEntity(id);
        if (dto.getPasswordHash() != null)
            user.setPasswordHash(dto.getPasswordHash());
        if (dto.getCustomerId() != null)
            user.setCustomerId(dto.getCustomerId());
        if (dto.getRole() != null)
            user.setRole(dto.getRole());
        if (dto.getStatus() != null)
            user.setStatus(dto.getStatus());
        return _toResponse(userRepository.save(user));
    }

    public void delete(Long id) {
        userRepository.delete(_findEntity(id));
    }

    @Transactional
    public void changePassword(
            Authentication authentication,
            ChangePasswordRequest request) {
        User user = ownershipService.getCurrentUser(authentication);

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Current password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    // private helpers
    // Find entity already has null exception handling
    private User _findEntity(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    private UserResponse _toResponse(User u) {
        return UserResponse.builder()
                .id(u.getId())
                .username(u.getUsername())
                .customerId(u.getCustomerId())
                .role(u.getRole())
                .status(u.getStatus())
                .build();
    }
}
