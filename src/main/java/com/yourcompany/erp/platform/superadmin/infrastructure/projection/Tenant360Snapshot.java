package com.yourcompany.erp.platform.superadmin.infrastructure.projection;

import com.yourcompany.erp.platform.audit.internal.AuditInternalApi;
import com.yourcompany.erp.platform.provisioning.application.dto.TenantSetupProgressView;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.tenants.application.readmodel.TenantSummaryProjection;
import com.yourcompany.erp.platform.tenants.domain.TenantSetupStatus;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;

import java.util.List;
import java.util.UUID;

public record Tenant360Snapshot(
        UUID tenantId,
        String legalName,
        String displayName,
        String slug,
        TenantStatus status,
        TenantSetupStatus setupStatus,
        TenantSummaryProjection summary,
        Subscription currentSubscription,
        TenantSetupProgressView setupProgress,
        List<AuditInternalApi.AuditEntrySnapshot> recentAuditLogs) {
}
