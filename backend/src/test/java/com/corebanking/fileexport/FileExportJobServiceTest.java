package com.corebanking.fileexport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.corebanking.shared.ForbiddenException;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
class FileExportJobServiceTest {
    @Mock private FileExportJobRepository jobRepository;
    @Mock private FileExportService fileExportService;
    @Mock private ApplicationEventPublisher eventPublisher;
    @Mock private Authentication authentication;

    @InjectMocks
    private FileExportJobService jobService;

    @Test
    void createJob_shouldPersistPendingJobAndPublishEvent() {
        UUID jobId = UUID.randomUUID();
        when(jobRepository.save(any(FileExportJob.class))).thenAnswer(invocation -> {
            FileExportJob job = invocation.getArgument(0);
            job.setId(jobId);
            return job;
        });

        var response = jobService.createJob(
                authentication,
                3L,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31),
                ExportFormat.PDF);

        assertThat(response.id()).isEqualTo(jobId);
        assertThat(response.accountId()).isEqualTo(3L);
        assertThat(response.format()).isEqualTo(ExportFormat.PDF);
        assertThat(response.status()).isEqualTo(FileExportJobStatus.PENDING);
        verify(fileExportService).assertCanAccess(authentication, 3L);
        verify(eventPublisher).publishEvent(new FileExportJobCreatedEvent(jobId));
    }

    @Test
    void createJob_shouldRejectReversedDateRange() {
        assertThatThrownBy(() -> jobService.createJob(
                authentication,
                3L,
                LocalDate.of(2026, 12, 31),
                LocalDate.of(2026, 12, 1),
                ExportFormat.EXCEL))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("fromDate must be before or equal to toDate");
    }

    @Test
    void getCompletedJob_shouldRejectPendingJob() {
        UUID jobId = UUID.randomUUID();
        FileExportJob job = FileExportJob.builder()
                .id(jobId)
                .accountId(3L)
                .status(FileExportJobStatus.PENDING)
                .build();
        when(jobRepository.findById(jobId)).thenReturn(Optional.of(job));

        assertThatThrownBy(() -> jobService.getCompletedJob(authentication, jobId))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("Export job is not completed");
    }
}
