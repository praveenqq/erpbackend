package com.yourcompany.erp.platform.superadmin.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.superadmin.domain.SuperAdminActionType;
import com.yourcompany.erp.platform.tenants.application.TenantModulesSnapshot;
import com.yourcompany.erp.platform.tenants.application.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SuperAdminModuleService {

    private final TenantService tenantService;
    private final SuperAdminActionRecorder actionRecorder;

    @Transactional(readOnly = true)
    public TenantModulesSnapshot getModules(UUID tenantId) {
        return tenantService.getModules(tenantId);
    }

    @Transactional
    public void enableModule(UUID tenantId, ModuleCode moduleCode, boolean enterpriseOverride,
                             String reason, UUID actorId) {
        if (reason == null || reason.isBlank()) {
            throw new BusinessException("REASON_REQUIRED", "Reason is required to enable module");
        }
        tenantService.enableModule(tenantId, moduleCode, enterpriseOverride, reason);
        actionRecorder.record(actorId, SuperAdminActionType.MODULE_ENABLED, tenantId,
                "MODULE", null, reason, null, moduleCode.name());
    }

    @Transactional
    public void disableModule(UUID tenantId, ModuleCode moduleCode, String reason, UUID actorId) {
        if (reason == null || reason.isBlank()) {
            throw new BusinessException("REASON_REQUIRED", "Reason is required to disable module");
        }
        tenantService.disableModule(tenantId, moduleCode, reason);
        actionRecorder.record(actorId, SuperAdminActionType.MODULE_DISABLED, tenantId,
                "MODULE", null, reason, moduleCode.name(), null);
    }
}
