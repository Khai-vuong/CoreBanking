package com.corebanking.analysis;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public final class AnalysisSwagger {
    private AnalysisSwagger() {
    }

    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @Tag(
            name = "Transaction Analysis",
            description = "Aggregated transaction metrics for weekly, quarterly and yearly periods")
    @SecurityRequirement(name = "bearerAuth")
    public @interface Resource {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(
            summary = "Get weekly transaction analysis",
            description = "Returns weekly aggregates. PostgreSQL week boundaries are used; omitted dates default to the current date.")
    @Parameters({
            @Parameter(name = "fromDate", description = "Optional inclusive start date (yyyy-MM-dd).", example = "2026-12-01"),
            @Parameter(name = "toDate", description = "Optional inclusive end date (yyyy-MM-dd).", example = "2026-12-31")
    })
    public @interface Weekly {
    }
}
