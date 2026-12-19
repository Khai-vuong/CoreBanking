package com.corebanking.fileexport;

import java.time.Instant;
import java.util.List;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.corebanking.fileexport.exporter.StatementExporter;

@Component
public class FileExportJobWorker {
    private final FileExportJobRepository jobRepository;
    private final FileExportService fileExportService;
    private final List<StatementExporter> exporters;

    public FileExportJobWorker(
            FileExportJobRepository jobRepository,
            FileExportService fileExportService,
            List<StatementExporter> exporters) {
        this.jobRepository = jobRepository;
        this.fileExportService = fileExportService;
        this.exporters = exporters;
    }

    @Async("fileExportExecutor")
    @Transactional
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void processAsync(FileExportJobCreatedEvent event) {
        FileExportJob job = jobRepository.findById(event.jobId()).orElse(null);
        if (job == null) {
            return;
        }
        job.setStatus(FileExportJobStatus.PROCESSING);
        jobRepository.save(job);
        try {
            StatementExportData data = fileExportService.generateStatement(
                    job.getAccountId(),
                    job.getFromDate(),
                    job.getToDate());
            StatementExporter exporter = _findExporter(job.getFormat());
            job.setContent(exporter.export(data));
            job.setContentType(exporter.contentType());
            job.setFilename("sao-ke-tai-khoan-" + job.getAccountId()
                    + "-" + job.getId() + "." + exporter.extension());
            job.setStatus(FileExportJobStatus.COMPLETED);
            job.setCompletedAt(Instant.now());
        } catch (RuntimeException exception) {
            job.setStatus(FileExportJobStatus.FAILED);
            job.setErrorMessage(_errorMessage(exception));
            job.setCompletedAt(Instant.now());
        }
        jobRepository.save(job);
    }

    private StatementExporter _findExporter(ExportFormat format) {
        return exporters.stream()
                .filter(exporter -> format == ExportFormat.EXCEL
                        ? exporter.extension().equals("xlsx")
                        : exporter.extension().equals("pdf"))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No exporter configured for " + format));
    }

    private String _errorMessage(RuntimeException exception) {
        return exception.getMessage() == null
                ? exception.getClass().getSimpleName()
                : exception.getMessage();
    }
}
