package com.yourcompany.erp.platform.superadmin.infrastructure.projection;

public record PlatformHealthSnapshot(
        long activeTenants,
        long suspendedTenants,
        long trialingSubscriptions,
        long pastDueSubscriptions,
        long failedProvisioningJobs,
        long pendingOutboxEvents,
        long failedWebhooks) {
}
