package com.corebanking.users;

import com.corebanking.users.dtos.ChangePasswordRequest;
import com.corebanking.users.dtos.CreateUserDto;
import com.corebanking.users.dtos.UpdateUserDto;
import com.corebanking.users.dtos.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public final class UserSwagger {
    private UserSwagger() {
    }

    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @Tag(name = "Users", description = "User administration and current-user operations")
    @SecurityRequirement(name = "bearerAuth")
    public @interface Resource {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(
            summary = "Create a user",
            description = "Creates a user account. The caller must have STAFF or ADMIN role. "
                    + "New users are created with CUSTOMER role by default when the service applies defaults.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "User created",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "403", description = "STAFF or ADMIN role required"),
            @ApiResponse(responseCode = "409", description = "Username already exists")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            description = "User information. Password is sent as plain text over HTTPS and must be encoded by the service.",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = CreateUserDto.class),
                    examples = @ExampleObject(
                            name = "Create customer user",
                            value = """
                                    {
                                      "username": "customer01",
                                      "passwordHash": "Customer@123",
                                      "customerId": 8,
                                      "role": "CUSTOMER",
                                      "status": "ACTIVE"
                                    }
                                    """)))
    public @interface Create {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(
            summary = "Get the current user",
            description = "Returns the user represented by the JWT subject.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Current user returned",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public @interface CurrentUser {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(
            summary = "Change the current user's password",
            description = "The current password must match the authenticated user's password. "
                    + "The new password must contain at least 8 characters.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Password changed"),
            @ApiResponse(responseCode = "400", description = "Invalid password or validation error"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ChangePasswordRequest.class),
                    examples = @ExampleObject(
                            name = "Change password",
                            value = """
                                    {
                                      "currentPassword": "OldPassword@123",
                                      "newPassword": "NewPassword@123"
                                    }
                                    """)))
    public @interface ChangePassword {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(
            summary = "Get a user by ID",
            description = "Returns one user. The caller must have STAFF or ADMIN role.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User returned",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "403", description = "STAFF or ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @Parameter(name = "id", description = "User identifier", required = true, example = "8")
    public @interface GetById {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(
            summary = "List users",
            description = "Returns a paginated list of users. The caller must have STAFF or ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paged users returned"),
            @ApiResponse(responseCode = "403", description = "STAFF or ADMIN role required")
    })
    @io.swagger.v3.oas.annotations.Parameters({
            @Parameter(name = "page", description = "Zero-based page index.", example = "0"),
            @Parameter(name = "size", description = "Number of records per page.", example = "10"),
            @Parameter(name = "sort", description = "Sort expression in field,direction format, for example username,asc.", example = "username,asc")
    })
    public @interface ListUsers {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(
            summary = "Update a user",
            description = "Updates the supplied user fields. Omitted fields keep their existing values.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User updated",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "403", description = "STAFF or ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = UpdateUserDto.class),
                    examples = @ExampleObject(
                            name = "Update user status",
                            value = """
                                    {
                                      "customerId": 8,
                                      "role": "CUSTOMER",
                                      "status": "ACTIVE"
                                    }
                                    """)))
    @Parameter(name = "id", description = "User identifier", required = true, example = "8")
    public @interface Update {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(
            summary = "Delete a user",
            description = "Permanently deletes a user. This operation is restricted to ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "User deleted"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @Parameter(name = "id", description = "User identifier", required = true, example = "8")
    public @interface Delete {
    }
}
