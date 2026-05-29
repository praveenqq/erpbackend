package com.yourcompany.erp.platform.tenants.application.usecase;

import com.yourcompany.erp.platform.moduleaccess.application.ModuleActivationService;
import com.yourcompany.erp.platform.moduleaccess.application.ModuleDeactivationService;
import com.yourcompany.erp.platform.moduleaccess.domain.EntitlementSource;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementJpaEntity;
import com.yourcompany.erp.platform.tenants.domain.event.TenantModuleChangedEvent;
import com.yourcompany.erp.platform.tenants.internal.TenantInternalApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SetTenantModuleEntitlementUseCase {

    private final ModuleActivationService activationService;
    private final ModuleDeactivationService deactivationService;
    private final TenantInternalApi tenantInternalApi;

    @Transactional
    public TenantModuleEntitlementJpaEntity execute(UUID tenantId, ModuleCode moduleCode,
                                                    boolean enable, boolean enterpriseOverride,
                                                    String reason) {
        TenantModuleEntitlementJpaEntity saved;
        if (enable) {
            saved = activationService.activate(tenantId, moduleCode, EntitlementSource.MANUAL_OVERRIDE,
                    null, reason, null);
        } else {
            saved = deactivationService.deactivate(tenantId, moduleCode, enterpriseOverride, null, reason);
        }
        tenantInternalApi.publishEvent(new TenantModuleChangedEvent(tenantId, moduleCode, enable,
                enterpriseOverride, reason), tenantId);
        return saved;
    }
}
