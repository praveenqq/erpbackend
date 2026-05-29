package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionPersistence subscriptionPersistence;
    private final SubscriptionAccessPolicy subscriptionAccessPolicy;

    @Transactional(readOnly = true)
    public boolean isActive(UUID tenantId) {
        return subscriptionAccessPolicy.isActive(tenantId);
    }

    @Transactional(readOnly = true)
    public Subscription getCurrent(UUID tenantId) {
        return subscriptionPersistence.findCurrentByTenantId(tenantId).orElse(null);
    }

    @Transactional(readOnly = true)
    public void assertAllowsAccess(UUID tenantId) {
        subscriptionAccessPolicy.assertAllowsTenantAccess(tenantId);
    }
}
