package com.yourcompany.erp.platform.tenants.application.readmodel;

import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import com.yourcompany.erp.platform.tenants.domain.TenantType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TenantSummaryProjection(
        UUID tenantId,
        String legalName,
        String displayName,
        String slug,
        TenantStatus status,
        TenantType type,
        String planCode,
        SubscriptionStatus subscriptionStatus,
        long enabledModuleCount,
        List<String> enabledModules,
        Instant createdAt,
        String healthStatus) {
}
