package com.yourcompany.erp.platform.moduleaccess.domain;

import java.util.List;
import java.util.UUID;

public record EntitlementDecision(
        boolean allowed,
        EntitlementDenyReason reasonCode,
        String humanMessage,
        ModuleCode moduleCode,
        FeatureCode featureCode,
        UUID tenantId,
        String subscriptionStatus,
        ModuleAccessStatus entitlementStatus,
        AccessMode accessMode,
        List<ModuleCode> missingDependencies,
        List<String> exceededLimits) {

    public static EntitlementDecision allow(UUID tenantId, ModuleCode moduleCode, ModuleAccessStatus status,
                                            AccessMode accessMode, String subscriptionStatus) {
        return new EntitlementDecision(true, EntitlementDenyReason.ALLOWED, null, moduleCode, null, tenantId,
                subscriptionStatus, status, accessMode, List.of(), List.of());
    }

    public static EntitlementDecision deny(EntitlementDenyReason reason, String message, UUID tenantId,
                                           ModuleCode moduleCode, FeatureCode featureCode,
                                           String subscriptionStatus, ModuleAccessStatus entitlementStatus,
                                           List<ModuleCode> missingDeps, List<String> exceededLimits) {
        return new EntitlementDecision(false, reason, message, moduleCode, featureCode, tenantId,
                subscriptionStatus, entitlementStatus, AccessMode.NO_ACCESS, missingDeps, exceededLimits);
    }
}
