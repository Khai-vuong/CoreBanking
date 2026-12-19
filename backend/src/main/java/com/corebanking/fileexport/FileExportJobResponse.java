package com.corebanking.fileexport;

import java.time.Instant;
import java.util.UUID;

import lombok.Builder;

@Builder
public record FileExportJobResponse(
        UUID id,
        Long accountId,
        ExportFormat format,
        FileExportJobStatus status,
        String filename,
        String errorMessage,
        Instant createdAt,
        Instant completedAt) {
}
