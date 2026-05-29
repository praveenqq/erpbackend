package com.yourcompany.erp.tenancy.guard;

import com.yourcompany.erp.platform.moduleaccess.application.EntitlementDecisionService;
import com.yourcompany.erp.platform.moduleaccess.domain.FeatureCode;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ModuleEntitlementGuard {

    private final EntitlementDecisionService entitlementDecisionService;

    public void assertModuleEnabled(ModuleCode moduleCode) {
        UUID tenantId = TenantContextHolder.tenantId();
        entitlementDecisionService.assertModuleAccess(tenantId, moduleCode, null, null, null);
    }

    public void assertFeatureEnabled(ModuleCode moduleCode, FeatureCode featureCode) {
        UUID tenantId = TenantContextHolder.tenantId();
        entitlementDecisionService.assertModuleAccess(tenantId, moduleCode, featureCode, null, null);
    }
}
