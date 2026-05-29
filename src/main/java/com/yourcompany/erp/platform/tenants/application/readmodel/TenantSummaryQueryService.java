package com.yourcompany.erp.platform.tenants.application.readmodel;

import com.yourcompany.erp.platform.plans.internal.PlanInternalApi;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionService;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.tenants.application.usecase.GetTenantHealthUseCase;
import com.yourcompany.erp.platform.tenants.application.usecase.GetTenantModulesUseCase;
import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.infrastructure.persistence.TenantPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantSummaryQueryService {

    private final TenantPersistence tenantPersistence;
    private final SubscriptionService subscriptionService;
    private final PlanInternalApi planInternalApi;
    private final GetTenantModulesUseCase getTenantModulesUseCase;
    private final GetTenantHealthUseCase getTenantHealthUseCase;

    @Transactional(readOnly = true)
    public TenantSummaryProjection getSummary(UUID tenantId) {
        Tenant tenant = tenantPersistence.getById(tenantId);
        Subscription sub = subscriptionService.getCurrent(tenantId);
        String planCode = null;
        if (sub != null) {
            planCode = planInternalApi.findPlanCodeById(sub.getPlanId());
        }
        var modules = getTenantModulesUseCase.execute(tenantId);
        var health = getTenantHealthUseCase.execute(tenantId);
        return new TenantSummaryProjection(
                tenant.getId(),
                tenant.getLegalName(),
                tenant.getDisplayName(),
                tenant.getSlug(),
                tenant.getStatus(),
                tenant.getType(),
                planCode,
                sub != null ? sub.getStatus() : null,
                modules.enabledModules().size(),
                modules.enabledModules().stream().map(Enum::name).toList(),
                tenant.getCreatedAt(),
                health.healthStatus());
    }
}
