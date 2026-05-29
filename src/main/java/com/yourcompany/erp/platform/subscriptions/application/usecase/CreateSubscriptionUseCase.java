package com.yourcompany.erp.platform.subscriptions.application.usecase;

import com.yourcompany.erp.platform.plans.application.PlanEntitlementResolver;
import com.yourcompany.erp.platform.plans.application.PlanSnapshot;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionLimitService;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionLifecycleNotifier;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionBillingCycle;
import com.yourcompany.erp.platform.subscriptions.domain.event.SubscriptionLifecycleEvent;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CreateSubscriptionUseCase {

    private final SubscriptionPersistence subscriptionPersistence;
    private final PlanEntitlementResolver planEntitlementResolver;
    private final SubscriptionLimitService limitService;
    private final SubscriptionLifecycleNotifier lifecycleNotifier;

    @Transactional
    public Subscription execute(UUID tenantId, UUID planId, UUID actorId) {
        PlanSnapshot snapshot = planEntitlementResolver.resolve(planId);
        Subscription sub = Subscription.createDraft(UUID.randomUUID(), tenantId, planId,
                snapshot.planCode(), snapshot.planName(), snapshot.priceAmount(),
                snapshot.currency(), SubscriptionBillingCycle.MONTHLY, actorId);
        sub.applyPlanSnapshot(snapshot.planVersionId(), snapshot.planCode(), snapshot.planName(),
                snapshot.planVersion(),
                snapshot.priceAmount(),
                planEntitlementResolver.modulesToJson(snapshot.modules()),
                planEntitlementResolver.limitsToJson(snapshot.limits()));
        sub = subscriptionPersistence.save(sub);
        limitService.syncLimitsFromSnapshot(sub);
        lifecycleNotifier.notifyLifecycle(sub.getId(), tenantId, "SUBSCRIPTION_CREATED", actorId, null,
                sub.getStatus().name(), null, SubscriptionLifecycleEvent.created(sub.getId(), tenantId));
        return sub;
    }
}
