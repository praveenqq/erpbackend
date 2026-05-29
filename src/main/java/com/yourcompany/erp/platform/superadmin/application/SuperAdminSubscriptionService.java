package com.yourcompany.erp.platform.superadmin.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionBillingQueryService;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionLifecycleService;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionService;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.internal.SubscriptionInternalApi;
import com.yourcompany.erp.platform.superadmin.domain.SuperAdminActionType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SuperAdminSubscriptionService {

    private final SubscriptionService subscriptionService;
    private final SubscriptionLifecycleService lifecycleService;
    private final SubscriptionInternalApi subscriptionInternalApi;
    private final SubscriptionBillingQueryService billingQueryService;
    private final SuperAdminActionRecorder actionRecorder;

    @Transactional(readOnly = true)
    public Subscription getForTenant(UUID tenantId) {
        Subscription sub = subscriptionService.getCurrent(tenantId);
        if (sub == null) {
            throw new BusinessException("SUBSCRIPTION_NOT_FOUND", "No subscription for tenant " + tenantId);
        }
        return sub;
    }

    @Transactional(readOnly = true)
    public SubscriptionBillingQueryService.BillingSnapshot getBilling(UUID tenantId) {
        return billingQueryService.getBillingForTenant(tenantId);
    }

    @Transactional
    public Subscription assignPlan(UUID tenantId, UUID planId, UUID actorId) {
        Subscription sub = lifecycleService.create(tenantId, planId, actorId);
        sub = lifecycleService.activate(sub.getId(), actorId);
        actionRecorder.record(actorId, SuperAdminActionType.SUBSCRIPTION_ASSIGNED, tenantId,
                "SUBSCRIPTION", sub.getId(), null, null, planId.toString());
        return sub;
    }

    @Transactional
    public Subscription changePlan(UUID tenantId, UUID newPlanId, String reason, UUID actorId) {
        Subscription current = getForTenant(tenantId);
        UUID oldPlanId = current.getPlanId();
        Subscription updated = lifecycleService.changePlan(current.getId(), newPlanId, actorId, reason);
        actionRecorder.record(actorId, SuperAdminActionType.SUBSCRIPTION_PLAN_CHANGED, tenantId,
                "SUBSCRIPTION", updated.getId(), reason, oldPlanId.toString(), newPlanId.toString());
        return updated;
    }

    @Transactional
    public Subscription extendTrial(UUID tenantId, int extraDays, String reason, UUID actorId) {
        if (reason == null || reason.isBlank()) {
            throw new BusinessException("REASON_REQUIRED", "Reason is required to extend trial");
        }
        Subscription sub = subscriptionInternalApi.extendTrial(getForTenant(tenantId).getId(), extraDays);
        actionRecorder.record(actorId, SuperAdminActionType.SUBSCRIPTION_TRIAL_EXTENDED, tenantId,
                "SUBSCRIPTION", sub.getId(), reason, null, "+" + extraDays + " days");
        return sub;
    }

    @Transactional
    public Subscription suspend(UUID tenantId, String reason, UUID actorId) {
        Subscription sub = lifecycleService.suspend(getForTenant(tenantId).getId(), reason, actorId);
        actionRecorder.record(actorId, SuperAdminActionType.SUBSCRIPTION_SUSPENDED, tenantId,
                "SUBSCRIPTION", sub.getId(), reason, null, sub.getStatus().name());
        return sub;
    }

    @Transactional
    public Subscription resume(UUID tenantId, UUID actorId) {
        Subscription sub = lifecycleService.resume(getForTenant(tenantId).getId(), actorId);
        actionRecorder.record(actorId, SuperAdminActionType.SUBSCRIPTION_RESUMED, tenantId,
                "SUBSCRIPTION", sub.getId(), null, null, sub.getStatus().name());
        return sub;
    }

    @Transactional
    public Subscription recalculateEntitlements(UUID tenantId, UUID actorId) {
        Subscription sub = getForTenant(tenantId);
        lifecycleService.recalculateEntitlements(sub.getId(), actorId);
        actionRecorder.record(actorId, SuperAdminActionType.ENTITLEMENTS_RECALCULATED, tenantId,
                "SUBSCRIPTION", sub.getId(), "Manual recalculate", null, null);
        return subscriptionService.getCurrent(tenantId);
    }
}
