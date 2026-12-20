package com.corebanking.auth;

import com.corebanking.auth.dtos.AuthResponse;
import com.corebanking.auth.dtos.LoginRequest;
import com.corebanking.auth.dtos.RegisterRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public final class AuthSwagger {
        private AuthSwagger() {
        }

        @Target(ElementType.TYPE)
        @Retention(RetentionPolicy.RUNTIME)
        @Tag(name = "Authentication", description = "Registration and JWT login")
        public @interface Resource {
        }

        @Target(ElementType.METHOD)
        @Retention(RetentionPolicy.RUNTIME)
        @Operation(summary = "Register a customer user", description = "Creates a new CUSTOMER user, hashes the password, and returns a JWT token. "
                        + "The username must be unique and the password must contain at least 8 characters.")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "User registered and token issued", content = @Content(schema = @Schema(implementation = AuthResponse.class))),
                        @ApiResponse(responseCode = "400", description = "Invalid registration request"),
                        @ApiResponse(responseCode = "409", description = "Username already exists")
        })
        @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json", schema = @Schema(implementation = RegisterRequest.class), examples = @ExampleObject(name = "Register example", value = """
                        {
                          "username": "customer01",
                          "password": "customer01",
                          "customerId": 8
                        }
                        """)))
        public @interface Register {
        }

        @Target(ElementType.METHOD)
        @Retention(RetentionPolicy.RUNTIME)
        @Operation(summary = "Login", description = "Authenticates a user and returns a JWT access token. "
                        + "Use the returned token in the Authorization header as `Bearer <token>`.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Login successful", content = @Content(schema = @Schema(implementation = AuthResponse.class))),
                        @ApiResponse(responseCode = "401", description = "Invalid username or password"),
                        @ApiResponse(responseCode = "403", description = "User is locked or disabled")
        })
        @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(mediaType = "application/json", schema = @Schema(implementation = LoginRequest.class), examples = {
                        @ExampleObject(name = "Admin account", description = "Tài khoản mẫu dành cho ADMIN.", value = """
                                        {
                                          "username": "admin.mock",
                                          "password": "Password123!"
                                        }
                                        """),
                        @ExampleObject(name = "Customer account", description = "Tài khoản mẫu dành cho CUSTOMER.", value = """
                                        {
                                          "username": "le.van.b",
                                          "password": "Password123!"
                                        }
                                        """)
        }))
        public @interface Login {
        }
}
