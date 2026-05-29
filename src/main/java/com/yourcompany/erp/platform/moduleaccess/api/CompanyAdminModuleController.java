package com.yourcompany.erp.platform.moduleaccess.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.moduleaccess.api.dto.ModuleAccessResponse;
import com.yourcompany.erp.platform.moduleaccess.application.EntitlementAuditService;
import com.yourcompany.erp.platform.moduleaccess.application.ModuleEntitlementQueryService;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.EntitlementAuditLogJpaEntity;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.TenantRequired;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/v1/admin/tenant")
@RequiredArgsConstructor
@TenantRequired
public class CompanyAdminModuleController {

    private final ModuleEntitlementQueryService queryService;
    private final EntitlementAuditService auditService;

    @GetMapping("/modules")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_VIEW + "')")
    public ApiResponse<List<ModuleAccessResponse>> modules() {
        UUID tenantId = TenantContextHolder.tenantId();
        return ApiResponse.ok(queryService.getModuleViews(tenantId).stream()
                .map(ModuleAccessResponse::from).toList());
    }

    @GetMapping("/modules/{moduleCode}/dependencies")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_VIEW + "')")
    public ApiResponse<Map<ModuleCode, java.util.Set<ModuleCode>>> dependencies(@PathVariable ModuleCode moduleCode) {
        return ApiResponse.ok(Map.of(moduleCode,
                queryService.getDependencyGraph().getOrDefault(moduleCode, java.util.Set.of())));
    }

    @GetMapping("/usage-limits")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_VIEW + "')")
    public ApiResponse<List<com.yourcompany.erp.platform.subscriptions.application.SubscriptionUsageService.UsageCounterSnapshot>> usageLimits() {
        UUID tenantId = TenantContextHolder.tenantId();
        return ApiResponse.ok(queryService.getUsageLimits(tenantId));
    }

    @GetMapping("/entitlement-audit")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_VIEW + "')")
    public ApiResponse<List<EntitlementAuditLogJpaEntity>> audit() {
        UUID tenantId = TenantContextHolder.tenantId();
        return ApiResponse.ok(auditService.getAuditLog(tenantId));
    }
}
