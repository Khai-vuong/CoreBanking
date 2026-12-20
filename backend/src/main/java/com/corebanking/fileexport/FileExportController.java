package com.corebanking.fileexport;

import java.time.LocalDate;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.corebanking.fileexport.exporter.StatementExporter;

@RestController
@RequestMapping("/api/v1/file-exports")
@FileExportSwagger.Resource
public class FileExportController {
    private final FileExportService fileExportService;
    private final FileExportJobService fileExportJobService;
    private final List<StatementExporter> exporters;

    public FileExportController(
            FileExportService fileExportService,
            FileExportJobService fileExportJobService,
            List<StatementExporter> exporters) {
        this.fileExportService = fileExportService;
        this.fileExportJobService = fileExportJobService;
        this.exporters = exporters;
    }

    @GetMapping("/statements")
    @FileExportSwagger.ExportStatement
    public ResponseEntity<byte[]> exportStatement(
            Authentication authentication,
            @RequestParam Long accountId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "EXCEL") ExportFormat format) {
        StatementExportData data = fileExportService.getStatement(
                authentication,
                accountId,
                fromDate,
                toDate);
        StatementExporter exporter = _findExporter(format);
        byte[] content = exporter.export(data);
        String filename = "sao-ke-tai-khoan-" + accountId + "." + exporter.extension();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(exporter.contentType()));
        headers.add(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment()
                        .filename(filename, StandardCharsets.UTF_8)
                        .build()
                        .toString());
        headers.setContentLength(content.length);
        return ResponseEntity.ok()
                .headers(headers)
                .body(content);
    }

    @PostMapping("/statements/async")
    @FileExportSwagger.CreateJob
    public FileExportJobResponse createStatementExportJob(
            Authentication authentication,
            @RequestParam Long accountId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "EXCEL") ExportFormat format) {
        return fileExportJobService.createJob(
                authentication,
                accountId,
                fromDate,
                toDate,
                format);
    }

    @GetMapping("/jobs/{jobId}")
    @FileExportSwagger.GetJob
    public FileExportJobResponse getStatementExportJob(
            Authentication authentication,
            @PathVariable UUID jobId) {
        return fileExportJobService.getJob(authentication, jobId);
    }

    @GetMapping("/jobs/{jobId}/download")
    @FileExportSwagger.DownloadJob
    public ResponseEntity<byte[]> downloadStatementExport(
            Authentication authentication,
            @PathVariable UUID jobId) {
        FileExportJob job = fileExportJobService.getCompletedJob(authentication, jobId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(job.getContentType()));
        headers.add(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment()
                        .filename(job.getFilename(), StandardCharsets.UTF_8)
                        .build()
                        .toString());
        headers.setContentLength(job.getContent().length);
        return ResponseEntity.ok()
                .headers(headers)
                .body(job.getContent());
    }

    private StatementExporter _findExporter(ExportFormat format) {
        return exporters.stream()
                .filter(exporter -> format == ExportFormat.EXCEL
                        ? exporter.extension().equals("xlsx")
                        : exporter.extension().equals("pdf"))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No exporter configured for " + format));
    }
}
