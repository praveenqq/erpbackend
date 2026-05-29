package com.yourcompany.erp.platform.provisioning.application.dto;

import com.yourcompany.erp.platform.provisioning.domain.TenantSetupStep;

import java.util.List;

public record TenantSetupProgressView(
        int setupProgressPercent,
        boolean minimumSetupComplete,
        List<String> completedSteps,
        List<String> pendingSteps,
        List<String> blockingSteps) {

    public static TenantSetupProgressView empty() {
        return new TenantSetupProgressView(0, false, List.of(), List.of(), List.of());
    }

    public static TenantSetupProgressView of(int percent, List<String> completed,
                                             List<String> pending, List<String> blocking) {
        boolean minimumComplete = completed.contains(TenantSetupStep.COMPANY_PROFILE.name())
                && completed.contains(TenantSetupStep.DEPARTMENTS.name());
        return new TenantSetupProgressView(percent, minimumComplete, completed, pending, blocking);
    }
}
