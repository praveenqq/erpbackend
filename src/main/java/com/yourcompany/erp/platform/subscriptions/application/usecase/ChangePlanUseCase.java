package com.yourcompany.erp.platform.subscriptions.application.usecase;

import com.yourcompany.erp.platform.plans.application.PlanEntitlementResolver;
import com.yourcompany.erp.platform.plans.application.PlanSnapshot;
import com.yourcompany.erp.platform.plans.internal.PlanInternalApi;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionEntitlementSyncService;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionLifecycleNotifier;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionChangeType;
import com.yourcompany.erp.platform.subscriptions.domain.event.SubscriptionLifecycleEvent;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ChangePlanUseCase {

    private final PlanInternalApi planInternalApi;
    private final SubscriptionPersistence subscriptionPersistence;
    private final PlanEntitlementResolver planEntitlementResolver;
    private final SubscriptionEntitlementSyncService entitlementSyncService;
    private final SubscriptionLifecycleNotifier lifecycleNotifier;

    @Transactional
    public Subscription execute(UUID subscriptionId, UUID newPlanId, UUID actorId, String reason) {
        Subscription sub = subscriptionPersistence.getByIdForUpdate(subscriptionId);
        UUID oldPlanId = sub.getPlanId();
        planInternalApi.validateUpgradePath(oldPlanId, newPlanId);
        SubscriptionChangeType changeType = resolveChangeType(oldPlanId, newPlanId);
        PlanSnapshot snapshot = planEntitlementResolver.resolve(newPlanId);
        sub.schedulePlanChange(newPlanId);
        sub.applyPlanSnapshot(snapshot.planVersionId(), snapshot.planCode(), snapshot.planName(),
                snapshot.planVersion(),
                snapshot.priceAmount(),
                planEntitlementResolver.modulesToJson(snapshot.modules()),
                planEntitlementResolver.limitsToJson(snapshot.limits()));
        sub = subscriptionPersistence.save(sub);
        entitlementSyncService.syncFromSubscription(sub);
        lifecycleNotifier.notifyLifecycle(sub.getId(), sub.getTenantId(), changeType.name(), actorId,
                oldPlanId.toString(), newPlanId.toString(), reason,
                SubscriptionLifecycleEvent.planChanged(sub.getId(), sub.getTenantId()));
        return sub;
    }

    private SubscriptionChangeType resolveChangeType(UUID oldPlanId, UUID newPlanId) {
        return planInternalApi.isUpgradeByPrice(oldPlanId, newPlanId)
                ? SubscriptionChangeType.UPGRADE
                : SubscriptionChangeType.DOWNGRADE;
    }
}
