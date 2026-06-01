package com.yourcompany.erp.platform.superadmin.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.application.EntitlementAuditService;
import com.yourcompany.erp.platform.moduleaccess.application.ModuleActivationService;
import com.yourcompany.erp.platform.moduleaccess.application.ModuleEntitlementQueryService;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.EntitlementAuditLogJpaEntity;
import com.yourcompany.erp.platform.superadmin.api.dto.SuperAdminModuleRequest;
import com.yourcompany.erp.platform.superadmin.api.dto.SuperAdminTenantModulesResponse;
import com.yourcompany.erp.platform.superadmin.api.dto.TrialModuleRequest;
import com.yourcompany.erp.platform.superadmin.application.SuperAdminModuleService;
import com.yourcompany.erp.security.currentuser.CurrentUserProvider;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.SystemOnly;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/super-admin/tenants/{tenantId}/modules")
@RequiredArgsConstructor
@SystemOnly
public class SuperAdminModuleController {

    private final SuperAdminModuleService moduleService;
    private final CurrentUserProvider currentUserProvider;
    private final ModuleEntitlementQueryService entitlementQueryService;
    private final EntitlementAuditService entitlementAuditService;
    private final ModuleActivationService moduleActivationService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_MODULE_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<SuperAdminTenantModulesResponse> list(@PathVariable UUID tenantId) {
        return ApiResponse.ok(SuperAdminTenantModulesResponse.from(
                tenantId, entitlementQueryService.getModuleViews(tenantId)));
    }

    @PatchMapping("/{moduleCode}/enable")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_MODULE_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<Void> enable(@PathVariable UUID tenantId,
                                    @PathVariable ModuleCode moduleCode,
                                    @Valid @RequestBody SuperAdminModuleRequest request) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        moduleService.enableModule(tenantId, moduleCode, request.isEnterpriseOverride(),
                request.getReason(), actor);
        return ApiResponse.ok(null, "Module enabled");
    }

    @PatchMapping("/{moduleCode}/disable")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_MODULE_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<Void> disable(@PathVariable UUID tenantId,
                                     @PathVariable ModuleCode moduleCode,
                                     @Valid @RequestBody SuperAdminModuleRequest request) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        moduleService.disableModule(tenantId, moduleCode, request.getReason(), actor);
        return ApiResponse.ok(null, "Module disabled");
    }

    @PostMapping("/{moduleCode}/trial")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_MODULE_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<Void> startTrial(@PathVariable UUID tenantId,
                                        @PathVariable ModuleCode moduleCode,
                                        @Valid @RequestBody TrialModuleRequest request) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        moduleActivationService.startTrial(tenantId, moduleCode, request.getTrialDays(), actor, request.getReason());
        return ApiResponse.ok(null, "Module trial started");
    }

    @GetMapping("/dependencies")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_MODULE_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<java.util.Map<ModuleCode, java.util.Set<ModuleCode>>> dependencyGraph(@PathVariable UUID tenantId) {
        return ApiResponse.ok(entitlementQueryService.getDependencyGraph());
    }

    @GetMapping("/entitlement-audit")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_AUDIT_READ + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<java.util.List<EntitlementAuditLogJpaEntity>> entitlementAudit(@PathVariable UUID tenantId) {
        return ApiResponse.ok(entitlementAuditService.getAuditLog(tenantId));
    }
}
