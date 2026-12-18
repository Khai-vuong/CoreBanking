package com.corebanking.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AlertServiceTest {
    @Mock
    private AlertRepository alertRepository;

    @InjectMocks
    private AlertService alertService;

    @Test
    void resolvesPendingAlert() {
        Alert alert = Alert.builder()
                .id(12L)
                .transactionId(42L)
                .reason("LARGE_TRANSACTION")
                .status(AlertStatus.PENDING)
                .build();
        when(alertRepository.findById(12L)).thenReturn(Optional.of(alert));
        when(alertRepository.save(alert)).thenReturn(alert);

        var response = alertService.resolve(12L);

        assertThat(response.getStatus()).isEqualTo(AlertStatus.RESOLVED);
        verify(alertRepository).save(eq(alert));
    }
}
