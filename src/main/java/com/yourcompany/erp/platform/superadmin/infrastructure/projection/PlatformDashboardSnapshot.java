package com.yourcompany.erp.platform.superadmin.infrastructure.projection;

import java.util.List;
import java.util.Map;

public record PlatformDashboardSnapshot(
        PlatformHealthSnapshot health,
        TenantCountsSnapshot tenants,
        SubscriptionCountsSnapshot subscriptions,
        Map<String, Long> moduleAdoption,
        List<RecentPlatformActionSnapshot> recentActions) {

    public record TenantCountsSnapshot(
            long total,
            long active,
            long suspended,
            long pending,
            long cancelled) {
    }

    public record SubscriptionCountsSnapshot(
            long active,
            long trialing,
            long pastDue,
            long expired,
            long cancelled) {
    }

    public record RecentPlatformActionSnapshot(
            java.util.UUID id,
            java.util.UUID actorUserId,
            String actionType,
            java.util.UUID targetTenantId,
            java.time.Instant createdAt) {
    }
}
