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
public class RenewSubscriptionUseCase {

    private final SubscriptionPersistence subscriptionPersistence;
    private final SubscriptionEntitlementSyncService entitlementSyncService;
    private final SubscriptionLifecycleNotifier lifecycleNotifier;

    @Transactional
    public Subscription execute(UUID subscriptionId, UUID actorId) {
        Subscription sub = subscriptionPersistence.getByIdForUpdate(subscriptionId);
        sub.renew();
        sub = subscriptionPersistence.save(sub);
        entitlementSyncService.syncFromSubscription(sub);
        lifecycleNotifier.notifyLifecycle(sub.getId(), sub.getTenantId(), "SUBSCRIPTION_RENEWED", actorId,
                null, sub.getCurrentPeriodEnd() != null ? sub.getCurrentPeriodEnd().toString() : null, null,
                SubscriptionLifecycleEvent.renewed(sub.getId(), sub.getTenantId()));
        return sub;
    }
}
