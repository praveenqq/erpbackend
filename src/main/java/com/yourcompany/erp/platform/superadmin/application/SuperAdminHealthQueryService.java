package com.yourcompany.erp.platform.superadmin.application;

import com.yourcompany.erp.platform.messaging.internal.OutboxInternalApi;
import com.yourcompany.erp.platform.provisioning.internal.ProvisioningInternalApi;
import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus;
import com.yourcompany.erp.platform.subscriptions.internal.SubscriptionInternalApi;
import com.yourcompany.erp.platform.superadmin.infrastructure.projection.PlatformHealthSnapshot;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import com.yourcompany.erp.platform.tenants.internal.TenantInternalApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SuperAdminHealthQueryService {

    private final TenantInternalApi tenantInternalApi;
    private final SubscriptionInternalApi subscriptionInternalApi;
    private final ProvisioningInternalApi provisioningInternalApi;
    private final OutboxInternalApi outboxInternalApi;

    @Transactional(readOnly = true)
    public PlatformHealthSnapshot getPlatformHealth() {
        long activeTenants = tenantInternalApi.countByStatus(TenantStatus.ACTIVE);
        long suspendedTenants = tenantInternalApi.countByStatus(TenantStatus.SUSPENDED);
        long trialing = subscriptionInternalApi.countByStatus(SubscriptionStatus.TRIALING);
        long pastDue = subscriptionInternalApi.countByStatus(SubscriptionStatus.PAST_DUE);
        long failedProvisioning = provisioningInternalApi.countFailedProvisioningJobs();
        long pendingOutbox = outboxInternalApi.countPendingEvents();
        long failedWebhooks = subscriptionInternalApi.countFailedWebhooks();
        return new PlatformHealthSnapshot(
                activeTenants, suspendedTenants, trialing, pastDue,
                failedProvisioning, pendingOutbox, failedWebhooks);
    }
}
