package com.corebanking.scheduling;

import com.corebanking.scheduling.dtos.CreateScheduledPaymentDto;
import com.corebanking.scheduling.dtos.ScheduledPaymentResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/scheduled-payments")
@ScheduledPaymentSwagger.Resource
public class ScheduledPaymentController {
    private final ScheduledPaymentService scheduledPaymentService;

    public ScheduledPaymentController(ScheduledPaymentService scheduledPaymentService) {
        this.scheduledPaymentService = scheduledPaymentService;
    }

    @PostMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @ScheduledPaymentSwagger.Create
    public ScheduledPaymentResponse create(
            Authentication authentication,
            @Valid @RequestBody CreateScheduledPaymentDto dto) {
        return scheduledPaymentService.create(authentication, dto);
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @ScheduledPaymentSwagger.ListAll
    public Page<ScheduledPaymentResponse> getCurrent(
            Authentication authentication,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return scheduledPaymentService.getCurrent(authentication, pageable);
    }

    @GetMapping("/me/{id}")
    @PreAuthorize("isAuthenticated()")
    @ScheduledPaymentSwagger.GetById
    public ScheduledPaymentResponse getCurrentById(
            Authentication authentication,
            @PathVariable Long id) {
        return scheduledPaymentService.getCurrentById(authentication, id);
    }

    @PatchMapping("/me/{id}/pause")
    @PreAuthorize("isAuthenticated()")
    @ScheduledPaymentSwagger.Pause
    public ScheduledPaymentResponse pause(
            Authentication authentication,
            @PathVariable Long id) {
        return scheduledPaymentService.pause(authentication, id);
    }

    @PatchMapping("/me/{id}/resume")
    @PreAuthorize("isAuthenticated()")
    @ScheduledPaymentSwagger.Resume
    public ScheduledPaymentResponse resume(
            Authentication authentication,
            @PathVariable Long id) {
        return scheduledPaymentService.resume(authentication, id);
    }

    @DeleteMapping("/me/{id}")
    @PreAuthorize("isAuthenticated()")
    @ScheduledPaymentSwagger.Cancel
    public ScheduledPaymentResponse cancel(
            Authentication authentication,
            @PathVariable Long id) {
        return scheduledPaymentService.cancel(authentication, id);
    }
}
