package com.corebanking.scheduling;

import com.corebanking.scheduling.dtos.CreateScheduledPaymentDto;
import com.corebanking.scheduling.dtos.ScheduledPaymentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public final class ScheduledPaymentSwagger {
    private ScheduledPaymentSwagger() {
    }

    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @Tag(name = "Scheduled Payments", description = "Recurring payments owned by the authenticated customer")
    @SecurityRequirement(name = "bearerAuth")
    public @interface Resource {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Create a scheduled payment", description = "Creates a recurring payment using a six-field cron expression.")
    @ApiResponse(responseCode = "200", description = "Scheduled payment created", content = @Content(schema = @Schema(implementation = ScheduledPaymentResponse.class)))
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = CreateScheduledPaymentDto.class), examples = @ExampleObject(name = "Monthly payment", value = """
            {
              "sourceAccountId": 3,
              "destinationAccountId": 5,
              "amount": 100000,
              "transactionFee": 0,
              "transactionLocation": "Swagger UI",
              "cronExpression": "0 0 1 * *"
            }
            """)))
    public @interface Create {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "List my scheduled payments", description = "Returns paginated scheduled payments owned by the authenticated customer.")
    @ApiResponse(responseCode = "200", description = "Scheduled payments returned")
    @Parameters({
            @Parameter(name = "page", description = "Zero-based page index.", example = "0"),
            @Parameter(name = "size", description = "Number of records per page.", example = "10"),
            @Parameter(name = "sort", description = "Sort expression in field,direction format, for example id,asc.", example = "id,asc")
    })
    public @interface ListAll {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Get my scheduled payment", description = "Returns one scheduled payment owned by the authenticated customer.")
    @ApiResponse(responseCode = "200", description = "Scheduled payment returned", content = @Content(schema = @Schema(implementation = ScheduledPaymentResponse.class)))
    public @interface GetById {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Pause a scheduled payment", description = "Pauses execution of an active scheduled payment.")
    @ApiResponse(responseCode = "200", description = "Scheduled payment paused", content = @Content(schema = @Schema(implementation = ScheduledPaymentResponse.class)))
    public @interface Pause {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Resume a scheduled payment", description = "Resumes execution of a paused scheduled payment.")
    @ApiResponse(responseCode = "200", description = "Scheduled payment resumed", content = @Content(schema = @Schema(implementation = ScheduledPaymentResponse.class)))
    public @interface Resume {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Cancel a scheduled payment", description = "Cancels a scheduled payment owned by the authenticated customer.")
    @ApiResponse(responseCode = "200", description = "Scheduled payment cancelled", content = @Content(schema = @Schema(implementation = ScheduledPaymentResponse.class)))
    public @interface Cancel {
    }
}
