package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.platform.plans.application.PlanSnapshot;
import com.yourcompany.erp.platform.plans.internal.PlanInternalApi;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantPlanUpgradeQueryService {

    private final SubscriptionPersistence subscriptionPersistence;
    private final PlanInternalApi planInternalApi;
    private final com.yourcompany.erp.platform.plans.application.PlanUpgradePolicyService upgradePolicyService;

    @Transactional(readOnly = true)
    public List<TenantPlanOption> listAvailablePlans(UUID tenantId) {
        Subscription subscription = subscriptionPersistence.findCurrentByTenantId(tenantId).orElse(null);
        if (subscription == null) {
            return planInternalApi.listPublicPlanSummaries().stream()
                    .map(this::toOption)
                    .toList();
        }
        UUID currentPlanId = subscription.getPlanId();
        List<TenantPlanOption> options = new ArrayList<>();
        for (PlanInternalApi.PublicPlanSummary plan : planInternalApi.listPublicPlanSummaries()) {
            if (plan.planId().equals(currentPlanId)) {
                options.add(toCurrentOption(plan));
                continue;
            }
            if (upgradePolicyService.isUpgradeAllowed(currentPlanId, plan.planId())) {
                options.add(toOption(plan));
            }
        }
        return options;
    }

    private TenantPlanOption toCurrentOption(PlanInternalApi.PublicPlanSummary plan) {
        PlanSnapshot snapshot = planInternalApi.getActivePlanVersion(plan.planCode());
        return new TenantPlanOption(plan.planId(), plan.planCode(), plan.planName(),
                snapshot.priceAmount(), snapshot.currency(), snapshot.modules(), true, true);
    }

    private TenantPlanOption toOption(PlanInternalApi.PublicPlanSummary plan) {
        PlanSnapshot snapshot = planInternalApi.getActivePlanVersion(plan.planCode());
        return new TenantPlanOption(plan.planId(), plan.planCode(), plan.planName(),
                snapshot.priceAmount(), snapshot.currency(), snapshot.modules(), false, true);
    }

    public record TenantPlanOption(
            UUID planId,
            String planCode,
            String planName,
            java.math.BigDecimal priceAmount,
            String currency,
            List<com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode> modules,
            boolean current,
            boolean selectable) {
    }
}
