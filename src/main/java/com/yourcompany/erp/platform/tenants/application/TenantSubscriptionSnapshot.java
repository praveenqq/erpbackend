package com.yourcompany.erp.platform.tenants.application;

import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus;

import java.time.Instant;
import java.util.UUID;

public record TenantSubscriptionSnapshot(
        UUID tenantId,
        UUID subscriptionId,
        UUID planId,
        SubscriptionStatus status,
        Instant startsAt,
        Instant endsAt) {
}
