package com.corebanking.fileexport;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corebanking.shared.ForbiddenException;
import com.corebanking.shared.ResourceNotFoundException;

@Service
public class FileExportJobService {
    private final FileExportJobRepository jobRepository;
    private final FileExportService fileExportService;
    private final ApplicationEventPublisher eventPublisher;

    public FileExportJobService(
            FileExportJobRepository jobRepository,
            FileExportService fileExportService,
            ApplicationEventPublisher eventPublisher) {
        this.jobRepository = jobRepository;
        this.fileExportService = fileExportService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public FileExportJobResponse createJob(
            Authentication authentication,
            Long accountId,
            LocalDate fromDate,
            LocalDate toDate,
            ExportFormat format) {
        _validateDates(fromDate, toDate);
        fileExportService.assertCanAccess(authentication, accountId);
        FileExportJob job = FileExportJob.builder()
                .id(UUID.randomUUID())
                .accountId(accountId)
                .fromDate(fromDate)
                .toDate(toDate)
                .format(format)
                .status(FileExportJobStatus.PENDING)
                .createdAt(Instant.now())
                .build();
        FileExportJob savedJob = jobRepository.save(job);
        eventPublisher.publishEvent(new FileExportJobCreatedEvent(savedJob.getId()));
        return _toResponse(savedJob);
    }

    @Transactional(readOnly = true)
    public FileExportJobResponse getJob(
            Authentication authentication,
            UUID jobId) {
        FileExportJob job = _findJob(jobId);
        fileExportService.assertCanAccess(authentication, job.getAccountId());
        return _toResponse(job);
    }

    @Transactional(readOnly = true)
    public FileExportJob getCompletedJob(
            Authentication authentication,
            UUID jobId) {
        FileExportJob job = _findJob(jobId);
        fileExportService.assertCanAccess(authentication, job.getAccountId());
        if (job.getStatus() != FileExportJobStatus.COMPLETED) {
            throw new ForbiddenException("Export job is not completed");
        }
        return job;
    }


    private FileExportJob _findJob(UUID jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Export job not found: " + jobId));
    }

    private FileExportJobResponse _toResponse(FileExportJob job) {
        return FileExportJobResponse.builder()
                .id(job.getId())
                .accountId(job.getAccountId())
                .format(job.getFormat())
                .status(job.getStatus())
                .filename(job.getFilename())
                .errorMessage(job.getErrorMessage())
                .createdAt(job.getCreatedAt())
                .completedAt(job.getCompletedAt())
                .build();
    }

    private void _validateDates(LocalDate fromDate, LocalDate toDate) {
        if (fromDate == null || toDate == null || fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("fromDate must be before or equal to toDate");
        }
    }

}
