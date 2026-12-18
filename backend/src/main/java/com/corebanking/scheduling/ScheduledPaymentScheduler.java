package com.corebanking.scheduling;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduledPaymentScheduler {
    private final ScheduledPaymentService scheduledPaymentService;

    public ScheduledPaymentScheduler(ScheduledPaymentService scheduledPaymentService) {
        this.scheduledPaymentService = scheduledPaymentService;
    }

    @Scheduled(fixedDelayString = "${SCHEDULING_POLL_INTERVAL_MS:60000}")
    public void pollDuePayments() {
        scheduledPaymentService.processDuePayments();
    }
}
