package com.yourcompany.erp.platform.subscriptions.application.usecase;

import com.yourcompany.erp.platform.subscriptions.application.SubscriptionEntitlementSyncService;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionLifecycleNotifier;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.domain.event.SubscriptionLifecycleEvent;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SuspendSubscriptionUseCase {

    private final SubscriptionPersistence subscriptionPersistence;
    private final SubscriptionEntitlementSyncService entitlementSyncService;
    private final SubscriptionLifecycleNotifier lifecycleNotifier;

    @Transactional
    public Subscription execute(UUID subscriptionId, String reason, UUID actorId) {
        Subscription sub = subscriptionPersistence.getByIdForUpdate(subscriptionId);
        sub.suspend(reason);
        sub = subscriptionPersistence.save(sub);
        entitlementSyncService.syncFromSubscription(sub);
        lifecycleNotifier.notifyLifecycle(sub.getId(), sub.getTenantId(), "SUBSCRIPTION_SUSPENDED", actorId,
                null, sub.getStatus().name(), reason,
                SubscriptionLifecycleEvent.suspended(sub.getId(), sub.getTenantId()));
        return sub;
    }
}
