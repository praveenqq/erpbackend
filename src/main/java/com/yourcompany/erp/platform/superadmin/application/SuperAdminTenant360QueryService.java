package com.yourcompany.erp.platform.superadmin.application;

import com.yourcompany.erp.platform.provisioning.application.TenantSetupWizardService;
import com.yourcompany.erp.platform.provisioning.application.dto.TenantSetupProgressView;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionService;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.superadmin.infrastructure.projection.Tenant360Snapshot;
import com.yourcompany.erp.platform.tenants.application.readmodel.TenantSummaryQueryService;
import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.internal.TenantInternalApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SuperAdminTenant360QueryService {

    private final TenantInternalApi tenantInternalApi;
    private final TenantSummaryQueryService summaryQueryService;
    private final SubscriptionService subscriptionService;
    private final TenantSetupWizardService setupWizardService;
    private final SuperAdminAuditQueryService auditQueryService;

    @Transactional(readOnly = true)
    public Tenant360Snapshot getTenant360(UUID tenantId) {
        Tenant tenant = tenantInternalApi.getById(tenantId);
        Subscription subscription = subscriptionService.getCurrent(tenantId);
        TenantSetupProgressView setup = setupWizardService.getProgress(tenantId);
        var recentAudit = auditQueryService.searchTenantAudit(tenantId,
                org.springframework.data.domain.PageRequest.of(0, 10));
        return new Tenant360Snapshot(
                tenant.getId(),
                tenant.getLegalName(),
                tenant.getDisplayName(),
                tenant.getSlug(),
                tenant.getStatus(),
                tenant.getSetupStatus(),
                summaryQueryService.getSummary(tenantId),
                subscription,
                setup,
                recentAudit.getContent());
    }
}
