package com.corebanking.basicstatistics;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public final class BasicStatisticSwagger {
    private BasicStatisticSwagger() {
    }

    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @Tag(name = "Basic Statistics", description = "Operational statistics by account tier and customer location")
    @SecurityRequirement(name = "bearerAuth")
    public @interface Resource {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Get statistics by account tier", description = "Returns account counts and successful transaction counts grouped by account tier.")
    @ApiResponse(responseCode = "200", description = "Tier statistics returned")
    public @interface ByTier {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Get customers by location", description = "Returns customer counts grouped by normalized location.")
    @ApiResponse(responseCode = "200", description = "Location statistics returned")
    public @interface ByLocation {
    }
}
