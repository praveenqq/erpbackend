package com.yourcompany.erp.platform.tenants.application.usecase;

import com.yourcompany.erp.platform.subscriptions.application.SubscriptionService;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.tenants.application.TenantSubscriptionSnapshot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetTenantSubscriptionUseCase {

    private final SubscriptionService subscriptionService;

    @Transactional(readOnly = true)
    public TenantSubscriptionSnapshot execute(UUID tenantId) {
        Subscription sub = subscriptionService.getCurrent(tenantId);
        if (sub == null) {
            return new TenantSubscriptionSnapshot(tenantId, null, null, null, null, null);
        }
        return new TenantSubscriptionSnapshot(
                tenantId, sub.getId(), sub.getPlanId(), sub.getStatus(),
                sub.getCurrentPeriodStart() != null ? sub.getCurrentPeriodStart() : sub.getStartsAt(),
                sub.getCurrentPeriodEnd() != null ? sub.getCurrentPeriodEnd() : sub.getEndsAt());
    }
}
