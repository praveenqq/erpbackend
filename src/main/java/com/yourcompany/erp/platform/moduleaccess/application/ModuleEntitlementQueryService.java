package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.platform.moduleaccess.domain.EntitlementDecision;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementJpaEntity;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementRepository;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionUsageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ModuleEntitlementQueryService {

    private final TenantModuleEntitlementRepository entitlementRepository;
    private final EntitlementDecisionService decisionService;
    private final TechnicalModuleRegistry technicalModuleRegistry;
    private final ModuleDependencyGraphService dependencyGraphService;
    private final SubscriptionUsageService usageService;

    @Transactional(readOnly = true)
    public List<ModuleAccessView> getModuleViews(UUID tenantId) {
        List<ModuleAccessView> views = new ArrayList<>();
        for (ModuleCode code : technicalModuleRegistry.allCodes()) {
            EntitlementDecision decision = decisionService.evaluate(tenantId, code, null);
            TenantModuleEntitlementJpaEntity ent = entitlementRepository
                    .findByTenantIdAndModuleCode(tenantId, code).orElse(null);
            views.add(new ModuleAccessView(
                    code,
                    decision.allowed(),
                    decision.reasonCode().name(),
                    decision.humanMessage(),
                    ent != null ? ent.getStatus().name() : "DISABLED",
                    ent != null ? ent.getAccessMode().name() : "NO_ACCESS",
                    ent != null && ent.getSource() != null ? ent.getSource().name() : null,
                    decision.missingDependencies().stream().map(Enum::name).toList()
            ));
        }
        return views;
    }

    @Transactional(readOnly = true)
    public List<SubscriptionUsageService.UsageCounterSnapshot> getUsageLimits(UUID tenantId) {
        return usageService.getUsage(tenantId);
    }

    @Transactional(readOnly = true)
    public Map<ModuleCode, java.util.Set<ModuleCode>> getDependencyGraph() {
        return dependencyGraphService.buildGraph();
    }

    public record ModuleAccessView(
            ModuleCode moduleCode,
            boolean canAccess,
            String reasonCode,
            String reasonMessage,
            String entitlementStatus,
            String accessMode,
            String source,
            List<String> missingDependencies) {
    }
}
