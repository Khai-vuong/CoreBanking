package com.corebanking.fileexport;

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

public final class FileExportSwagger {
    private FileExportSwagger() {
    }

    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @Tag(name = "File Export", description = "Account statement export in Excel or PDF, including asynchronous jobs")
    @SecurityRequirement(name = "bearerAuth")
    public @interface Resource {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Export an account statement", description = "Downloads a statement for the selected account and date range. Set format to EXCEL or PDF. The response includes Content-Disposition with the correct filename.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statement file", content = {
                    @Content(mediaType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", schema = @Schema(type = "string", format = "binary")),
                    @Content(mediaType = "application/pdf", schema = @Schema(type = "string", format = "binary"))
            }),
            @ApiResponse(responseCode = "400", description = "Invalid date range or format"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @Parameters({
            @Parameter(name = "accountId", description = "Account identifier.", required = true, example = "3"),
            @Parameter(name = "fromDate", description = "Inclusive start date (yyyy-MM-dd).", required = true, example = "2026-12-01"),
            @Parameter(name = "toDate", description = "Inclusive end date (yyyy-MM-dd).", required = true, example = "2026-12-31"),
            @Parameter(name = "format", description = "Export format.", required = true, example = "EXCEL")
    })
    public @interface ExportStatement {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Create an asynchronous statement export", description = "Creates a background export job and returns its job ID. Poll the job endpoint until status is COMPLETED.")
    @ApiResponse(responseCode = "200", description = "Export job created")
    @Parameters({
            @Parameter(name = "accountId", description = "Account identifier.", required = true, example = "3"),
            @Parameter(name = "fromDate", description = "Inclusive start date (yyyy-MM-dd).", required = true, example = "2026-12-01"),
            @Parameter(name = "toDate", description = "Inclusive end date (yyyy-MM-dd).", required = true, example = "2026-12-31"),
            @Parameter(name = "format", description = "Export format.", required = true, example = "PDF")
    })
    public @interface CreateJob {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Get export job status", description = "Returns the current status and metadata of an asynchronous statement export job.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Job status returned"),
            @ApiResponse(responseCode = "404", description = "Job not found")
    })
    public @interface GetJob {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Download a completed export", description = "Downloads the generated Excel or PDF file. The job must have status COMPLETED.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Export file", content = @Content(schema = @Schema(type = "string", format = "binary"))),
            @ApiResponse(responseCode = "409", description = "Export job is not completed"),
            @ApiResponse(responseCode = "404", description = "Job not found")
    })
    public @interface DownloadJob {
    }
}
