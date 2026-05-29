package com.yourcompany.erp.platform.superadmin.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.superadmin.application.SuperAdminDashboardQueryService;
import com.yourcompany.erp.platform.superadmin.infrastructure.projection.PlatformDashboardSnapshot;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.SystemOnly;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/super-admin/dashboard")
@RequiredArgsConstructor
@SystemOnly
public class SuperAdminDashboardController {

    private final SuperAdminDashboardQueryService dashboardQueryService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_TENANT_READ + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<PlatformDashboardSnapshot> dashboard() {
        return ApiResponse.ok(dashboardQueryService.getDashboard());
    }
}
