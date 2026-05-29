package com.yourcompany.erp.platform.tenants.api.dto;

import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus;
import com.yourcompany.erp.platform.tenants.application.TenantSubscriptionSnapshot;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class TenantSubscriptionResponse {

    private final UUID tenantId;
    private final UUID subscriptionId;
    private final UUID planId;
    private final SubscriptionStatus status;
    private final Instant startsAt;
    private final Instant endsAt;

    public static TenantSubscriptionResponse from(TenantSubscriptionSnapshot snapshot) {
        return TenantSubscriptionResponse.builder()
                .tenantId(snapshot.tenantId())
                .subscriptionId(snapshot.subscriptionId())
                .planId(snapshot.planId())
                .status(snapshot.status())
                .startsAt(snapshot.startsAt())
                .endsAt(snapshot.endsAt())
                .build();
    }
}
