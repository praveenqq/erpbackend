package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ModuleAccessChecker {

    private final EntitlementService entitlementService;

    public boolean check(ModuleCode moduleCode) {
        var tenantId = TenantContextHolder.tenantId();
        return tenantId != null && entitlementService.isModuleEnabled(tenantId, moduleCode);
    }
}
