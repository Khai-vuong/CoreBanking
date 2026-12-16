package com.corebanking.alerts.dtos;

import com.corebanking.alerts.AlertStatus;

public record AlertResponse(Long id, Long transactionId, String reason, AlertStatus status) {
}
