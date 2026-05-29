package com.yourcompany.erp.platform.tenants.application.usecase;

import com.yourcompany.erp.platform.moduleaccess.application.EntitlementDecisionService;
import com.yourcompany.erp.platform.moduleaccess.domain.EntitlementDecision;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.internal.ModuleAccessInternalApi;
import com.yourcompany.erp.platform.tenants.application.TenantModulesSnapshot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetTenantModulesUseCase {

    private final ModuleAccessInternalApi moduleAccessInternalApi;
    private final EntitlementDecisionService decisionService;

    @Transactional(readOnly = true)
    public TenantModulesSnapshot execute(UUID tenantId) {
        List<ModuleCode> enabled = moduleAccessInternalApi.listModuleCodes(tenantId).stream()
                .filter(code -> isAccessible(tenantId, code))
                .toList();
        return new TenantModulesSnapshot(tenantId, enabled);
    }

    private boolean isAccessible(UUID tenantId, ModuleCode moduleCode) {
        EntitlementDecision decision = decisionService.evaluate(tenantId, moduleCode, null);
        return decision.allowed();
    }

    @Transactional(readOnly = true)
    public List<ModuleCode> enabledFromStore(UUID tenantId) {
        return moduleAccessInternalApi.enabledModuleCodes(tenantId, Instant.now());
    }
}
