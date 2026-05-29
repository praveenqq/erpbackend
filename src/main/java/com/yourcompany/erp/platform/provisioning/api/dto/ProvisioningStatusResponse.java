package com.yourcompany.erp.platform.provisioning.api.dto;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class ProvisioningStatusResponse {
    UUID tenantId;
    UUID jobId;
    String status;
    String currentStep;
    int setupProgressPercent;
    List<StepStatus> steps;
    String lastError;
    Instant startedAt;
    Instant completedAt;

    @Value
    @Builder
    public static class StepStatus {
        String stepCode;
        String status;
        String failureReason;
        Instant startedAt;
        Instant completedAt;
    }
}
