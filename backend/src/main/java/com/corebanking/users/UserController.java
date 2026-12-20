package com.corebanking.users;

import com.corebanking.users.dtos.CreateUserDto;
import com.corebanking.users.dtos.ChangePasswordRequest;
import com.corebanking.users.dtos.UpdateUserDto;
import com.corebanking.users.dtos.UserResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springdoc.core.annotations.ParameterObject;

@RestController
@RequestMapping("/api/v1/users")
@UserSwagger.Resource
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @UserSwagger.Create
    public UserResponse create(@Valid @RequestBody CreateUserDto dto) {
        return userService.create(dto);
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @UserSwagger.CurrentUser
    public UserResponse getCurrentUser(Authentication authentication) {
        return userService.getCurrentUser(authentication);
    }

    @PatchMapping("/me/password")
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @UserSwagger.ChangePassword
    public void changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(authentication, request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @UserSwagger.GetById
    public UserResponse getById(@PathVariable Long id) {
        return userService.getById(id);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @UserSwagger.ListUsers
    public Page<UserResponse> getBulk(
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return userService.getBulk(pageable);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @UserSwagger.Update
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UpdateUserDto dto) {
        return userService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204 status
    @UserSwagger.Delete
    public void delete(@PathVariable Long id) {
        userService.delete(id);
    }
}
