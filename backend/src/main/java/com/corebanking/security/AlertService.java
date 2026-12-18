package com.corebanking.security;

import com.corebanking.security.dtos.AlertResponse;
import com.corebanking.shared.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AlertService {
    private final AlertRepository alertRepository;

    public AlertService(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    @Transactional(readOnly = true)
    public Page<AlertResponse> getAlerts(
            Long accountId,
            AlertStatus status,
            Pageable pageable) {
        return alertRepository.search(accountId, status, pageable)
                .map(this::_toResponse);
    }

    @Transactional(readOnly = true)
    public AlertResponse getById(Long id) {
        return _toResponse(_findEntity(id));
    }

    @Transactional
    public AlertResponse resolve(Long id) {
        Alert alert = _findEntity(id);
        alert.setStatus(AlertStatus.RESOLVED);
        return _toResponse(alertRepository.save(alert));
    }

    @Transactional
    public void createAlert(Long transactionId, String reason) {
        if (alertRepository.existsByTransactionIdAndReason(transactionId, reason)) {
            return;
        }

        Alert alert = Alert.builder()
                .transactionId(transactionId)
                .reason(reason)
                .status(AlertStatus.PENDING)
                .build();

        alertRepository.save(alert);
    }

    private Alert _findEntity(Long id) {
        return alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + id));
    }

    private AlertResponse _toResponse(Alert alert) {
        return AlertResponse.builder()
                .id(alert.getId())
                .transactionId(alert.getTransactionId())
                .reason(alert.getReason())
                .status(alert.getStatus())
                .build();
    }
}
