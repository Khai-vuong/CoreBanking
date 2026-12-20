package com.corebanking.security;

import com.corebanking.security.dtos.AlertResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public final class AlertSwagger {
    private AlertSwagger() {
    }

    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @Tag(name = "Fraud Alerts", description = "Fraud detection alerts and resolution workflow")
    @SecurityRequirement(name = "bearerAuth")
    public @interface Resource {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Search fraud alerts", description = "Returns alerts with optional accountId and status filters. Results are paginated.")
    @ApiResponse(responseCode = "200", description = "Alerts returned")
    @Parameters({
            @Parameter(name = "page", description = "Zero-based page index.", example = "0"),
            @Parameter(name = "size", description = "Number of records per page.", example = "10"),
            @Parameter(name = "sort", description = "Sort expression in field,direction format, for example createdAt,desc.", example = "createdAt,desc"),
            @Parameter(name = "accountId", description = "Optional account identifier filter.", example = "3"),
            @Parameter(name = "status", description = "Optional alert status filter, for example PENDING or RESOLVED.", example = "PENDING")
    })
    public @interface ListAll {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Get a fraud alert", description = "Returns one fraud alert by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Alert returned", content = @Content(schema = @Schema(implementation = AlertResponse.class))),
            @ApiResponse(responseCode = "404", description = "Alert not found")
    })
    public @interface GetById {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Resolve a fraud alert", description = "Changes a pending alert to RESOLVED. Available to STAFF and ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Alert resolved", content = @Content(schema = @Schema(implementation = AlertResponse.class))),
            @ApiResponse(responseCode = "404", description = "Alert not found")
    })
    public @interface Resolve {
    }
}
