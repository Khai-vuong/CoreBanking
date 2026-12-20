package com.corebanking.accounts;

import com.corebanking.accounts.dtos.AccountResponse;
import com.corebanking.accounts.dtos.CreateAccountDto;
import com.corebanking.accounts.dtos.CreateOwnAccountDto;
import com.corebanking.accounts.dtos.UpdateAccountDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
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

public final class AccountSwagger {
    private AccountSwagger() {
    }

    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @Tag(name = "Accounts", description = "Account creation, lookup, balance and status management")
    @SecurityRequirement(name = "bearerAuth")
    public @interface Resource {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Create an account", description = "Creates an account for a customer. STAFF and ADMIN can use this endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Account created", content = @Content(schema = @Schema(implementation = AccountResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid account request"),
            @ApiResponse(responseCode = "404", description = "Customer not found")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = CreateAccountDto.class), examples = @ExampleObject(name = "Create account", value = """
            {
              "customerId": 1,
              "balance": 10000000,
              "transactionLimit": 100000000,
              "status": "ACTIVE"
            }
            """)))
    public @interface Create {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "List my accounts", description = "Returns paginated accounts owned by the authenticated customer.")
    @ApiResponse(responseCode = "200", description = "Accounts returned")
    @Parameters({
            @Parameter(name = "page", description = "Zero-based page index.", example = "0"),
            @Parameter(name = "size", description = "Number of records per page.", example = "10"),
            @Parameter(name = "sort", description = "Sort expression in field,direction format, for example id,asc.", example = "id,asc")
    })
    public @interface CurrentList {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Get my account", description = "Returns one account owned by the authenticated customer.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account returned", content = @Content(schema = @Schema(implementation = AccountResponse.class))),
            @ApiResponse(responseCode = "404", description = "Account not found or not owned by the current customer")
    })
    public @interface CurrentGet {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Create my account", description = "Creates an account for the authenticated customer using the configured customer policy.")
    @ApiResponse(responseCode = "201", description = "Account created", content = @Content(schema = @Schema(implementation = AccountResponse.class)))
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = CreateOwnAccountDto.class), examples = @ExampleObject(name = "Create my account", value = """
            {
              "transactionLimit": 100000000
            }
            """)))
    public @interface CurrentCreate {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Lock my account", description = "Locks an account owned by the authenticated customer.")
    @ApiResponse(responseCode = "200", description = "Account locked", content = @Content(schema = @Schema(implementation = AccountResponse.class)))
    public @interface CurrentLock {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Get account by ID", description = "Returns an account by ID for STAFF or ADMIN.")
    @ApiResponse(responseCode = "200", description = "Account returned", content = @Content(schema = @Schema(implementation = AccountResponse.class)))
    public @interface GetById {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "List all accounts", description = "Returns a paginated account list for STAFF or ADMIN.")
    @ApiResponse(responseCode = "200", description = "Accounts returned")
    @Parameters({
            @Parameter(name = "page", description = "Zero-based page index.", example = "0"),
            @Parameter(name = "size", description = "Number of records per page.", example = "10"),
            @Parameter(name = "sort", description = "Sort expression in field,direction format, for example id,asc.", example = "id,asc")
    })
    public @interface ListAll {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Update an account", description = "Updates transaction limit or status. Account status changes are recorded in the audit history.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account updated", content = @Content(schema = @Schema(implementation = AccountResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid account update"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = UpdateAccountDto.class), examples = @ExampleObject(name = "Update account", value = """
            {
              "transactionLimit": 150000000,
              "status": "ACTIVE",
              "reason": "Limit updated after review"
            }
            """)))
    public @interface Update {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Delete an account", description = "Permanently deletes an account. This operation is restricted to ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Account deleted"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    public @interface Delete {
    }
}
