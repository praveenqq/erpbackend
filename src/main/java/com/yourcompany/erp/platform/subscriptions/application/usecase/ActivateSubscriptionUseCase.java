package com.yourcompany.erp.platform.subscriptions.application.usecase;

import com.yourcompany.erp.platform.subscriptions.application.SubscriptionEntitlementSyncService;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionLimitService;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionLifecycleNotifier;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.domain.event.SubscriptionActivatedEvent;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ActivateSubscriptionUseCase {

    private final SubscriptionPersistence subscriptionPersistence;
    private final SubscriptionEntitlementSyncService entitlementSyncService;
    private final SubscriptionLimitService limitService;
    private final SubscriptionLifecycleNotifier lifecycleNotifier;

    @Transactional
    public Subscription execute(UUID subscriptionId, UUID actorId) {
        Subscription sub = subscriptionPersistence.getByIdForUpdate(subscriptionId);
        String oldStatus = sub.getStatus().name();
        sub.activate();
        sub = subscriptionPersistence.save(sub);
        limitService.syncLimitsFromSnapshot(sub);
        entitlementSyncService.syncFromSubscription(sub);
        lifecycleNotifier.notify(sub.getId(), sub.getTenantId(), "SUBSCRIPTION_ACTIVATED", actorId,
                oldStatus, sub.getStatus().name(), null, new SubscriptionActivatedEvent(sub.getId(), sub.getTenantId()));
        return sub;
    }
}
