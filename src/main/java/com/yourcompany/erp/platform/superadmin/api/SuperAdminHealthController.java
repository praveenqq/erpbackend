package com.yourcompany.erp.platform.superadmin.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.superadmin.application.SuperAdminHealthQueryService;
import com.yourcompany.erp.platform.superadmin.infrastructure.projection.PlatformHealthSnapshot;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.SystemOnly;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/super-admin/health")
@RequiredArgsConstructor
@SystemOnly
public class SuperAdminHealthController {

    private final SuperAdminHealthQueryService healthQueryService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_TENANT_READ + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<PlatformHealthSnapshot> platformHealth() {
        return ApiResponse.ok(healthQueryService.getPlatformHealth());
    }
}
