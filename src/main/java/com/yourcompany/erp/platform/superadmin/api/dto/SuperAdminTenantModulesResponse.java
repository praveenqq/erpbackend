package com.yourcompany.erp.platform.superadmin.api.dto;

import com.yourcompany.erp.platform.moduleaccess.api.dto.ModuleAccessResponse;
import com.yourcompany.erp.platform.moduleaccess.application.ModuleEntitlementQueryService;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class SuperAdminTenantModulesResponse {

    private final UUID tenantId;
    private final List<ModuleCode> enabledModules;
    private final List<ModuleAccessResponse> modules;

    public static SuperAdminTenantModulesResponse from(UUID tenantId,
                                                       List<ModuleEntitlementQueryService.ModuleAccessView> views) {
        List<ModuleAccessResponse> modules = views.stream()
                .map(ModuleAccessResponse::from)
                .toList();
        List<ModuleCode> enabled = views.stream()
                .filter(ModuleEntitlementQueryService.ModuleAccessView::canAccess)
                .map(ModuleEntitlementQueryService.ModuleAccessView::moduleCode)
                .toList();
        return SuperAdminTenantModulesResponse.builder()
                .tenantId(tenantId)
                .enabledModules(enabled)
                .modules(modules)
                .build();
    }
}
