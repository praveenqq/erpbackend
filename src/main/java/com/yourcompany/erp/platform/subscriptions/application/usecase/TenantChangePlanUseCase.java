package com.yourcompany.erp.platform.subscriptions.application.usecase;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.plans.internal.PlanInternalApi;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TenantChangePlanUseCase {

    private final SubscriptionPersistence subscriptionPersistence;
    private final ChangePlanUseCase changePlanUseCase;
    private final PlanInternalApi planInternalApi;

    @Transactional
    public Subscription execute(UUID tenantId, String targetPlanCode, UUID actorId, String reason) {
        Subscription subscription = subscriptionPersistence.findCurrentByTenantId(tenantId)
                .orElseThrow(() -> new BusinessException("SUBSCRIPTION_NOT_FOUND",
                        "Tenant has no active subscription"));
        UUID targetPlanId = planInternalApi.findPlanIdByCode(targetPlanCode);
        if (targetPlanId == null) {
            throw new BusinessException("PLAN_NOT_FOUND", "Plan not found: " + targetPlanCode);
        }
        return changePlanUseCase.execute(subscription.getId(), targetPlanId, actorId, reason);
    }
}
