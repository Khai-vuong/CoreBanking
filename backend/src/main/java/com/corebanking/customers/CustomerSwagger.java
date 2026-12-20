package com.corebanking.customers;

import com.corebanking.customers.dtos.CreateCustomerDto;
import com.corebanking.customers.dtos.CustomerResponse;
import com.corebanking.customers.dtos.UpdateCustomerContactDto;
import com.corebanking.customers.dtos.UpdateCustomerDto;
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

public final class CustomerSwagger {
    private CustomerSwagger() {
    }

    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @Tag(name = "Customers", description = "Customer profile and contact management")
    @SecurityRequirement(name = "bearerAuth")
    public @interface Resource {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Create a customer", description = "Creates a customer profile. The email address must be unique.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Customer created", content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid customer request"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = CreateCustomerDto.class), examples = @ExampleObject(name = "Create customer", value = """
            {
              "name": "Nguyen Van A",
              "email": "nguyen.van.a@example.com",
              "phone": "0900000001",
              "location": "Ho Chi Minh city",
              "customerType": "PERSONAL"
            }
            """)))
    public @interface Create {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Get my customer profile", description = "Returns the customer profile associated with the authenticated user.")
    @ApiResponse(responseCode = "200", description = "Profile returned", content = @Content(schema = @Schema(implementation = CustomerResponse.class)))
    public @interface CurrentGet {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Update my contact details", description = "Updates the authenticated customer's email and phone number.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contact details updated", content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid contact details"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = UpdateCustomerContactDto.class), examples = @ExampleObject(name = "Update contact", value = """
            {
              "email": "nguyen.van.a.updated@example.com",
              "phone": "0900000099"
            }
            """)))
    public @interface CurrentUpdateContact {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Get customer by ID", description = "Returns a customer profile by ID for STAFF or ADMIN.")
    @ApiResponse(responseCode = "200", description = "Customer returned", content = @Content(schema = @Schema(implementation = CustomerResponse.class)))
    public @interface GetById {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "List customers", description = "Returns a paginated customer list for STAFF or ADMIN.")
    @ApiResponse(responseCode = "200", description = "Customers returned")
    @Parameters({
            @Parameter(name = "page", description = "Zero-based page index.", example = "0"),
            @Parameter(name = "size", description = "Number of records per page.", example = "10"),
            @Parameter(name = "sort", description = "Sort expression in field,direction format, for example name,asc.", example = "name,asc")
    })
    public @interface ListAll {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Update a customer", description = "Updates customer profile fields for STAFF or ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Customer updated", content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid customer update"),
            @ApiResponse(responseCode = "404", description = "Customer not found")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = UpdateCustomerDto.class), examples = @ExampleObject(name = "Update customer", value = """
            {
              "name": "Nguyen Van A Updated",
              "email": "nguyen.van.a.updated@example.com",
              "phone": "0900000099",
              "location": "Ho Chi Minh city",
              "customerType": "VIP"
            }
            """)))
    public @interface Update {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Delete a customer", description = "Permanently deletes a customer. This operation is restricted to ADMIN.")
    @ApiResponse(responseCode = "204", description = "Customer deleted")
    public @interface Delete {
    }
}
