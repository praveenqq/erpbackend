package com.yourcompany.erp.platform.subscriptions.application.usecase;

import com.yourcompany.erp.platform.subscriptions.application.EntitlementMismatchDetector;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionLifecycleNotifier;
import com.yourcompany.erp.platform.subscriptions.domain.event.SubscriptionLifecycleEvent;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ManualEntitlementRecalculateUseCase {

    private final EntitlementMismatchDetector mismatchDetector;
    private final SubscriptionPersistence subscriptionPersistence;
    private final SubscriptionLifecycleNotifier lifecycleNotifier;

    @Transactional
    public void execute(UUID subscriptionId, UUID actorId) {
        var sub = subscriptionPersistence.getById(subscriptionId);
        mismatchDetector.repair(sub.getTenantId());
        lifecycleNotifier.notifyLifecycle(subscriptionId, sub.getTenantId(), "ENTITLEMENTS_RECALCULATED",
                actorId, null, null, "Manual recalculate",
                SubscriptionLifecycleEvent.entitlementsChanged(subscriptionId, sub.getTenantId()));
    }
}
