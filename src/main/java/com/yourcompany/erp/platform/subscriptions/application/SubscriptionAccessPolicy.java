package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SubscriptionAccessPolicy {

    private final SubscriptionPersistence subscriptionPersistence;

    public void assertAllowsTenantAccess(UUID tenantId) {
        Subscription sub = subscriptionPersistence.findCurrentByTenantId(tenantId).orElse(null);
        if (sub == null) {
            throw new BusinessException("SUBSCRIPTION_NOT_FOUND", "No subscription for tenant");
        }
        if (!sub.allowsAccess()) {
            throw new BusinessException("SUBSCRIPTION_INACTIVE",
                    "Subscription does not allow access (status=" + sub.getStatus() + ")");
        }
    }

    public boolean isActive(UUID tenantId) {
        return subscriptionPersistence.findCurrentByTenantId(tenantId)
                .map(Subscription::allowsAccess)
                .orElse(false);
    }
}
