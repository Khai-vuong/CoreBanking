package com.corebanking.security.dtos;

import com.corebanking.security.AlertStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AlertResponse {
    private Long id;
    private Long transactionId;
    private String reason;
    private AlertStatus status;
}
