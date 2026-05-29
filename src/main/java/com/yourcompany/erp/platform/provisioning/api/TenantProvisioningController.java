package com.yourcompany.erp.platform.provisioning.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.provisioning.api.dto.ProvisioningStatusResponse;
import com.yourcompany.erp.platform.provisioning.application.usecase.GetProvisioningStatusUseCase;
import com.yourcompany.erp.platform.provisioning.application.usecase.ProvisionTenantWorkspaceUseCase;
import com.yourcompany.erp.platform.tenants.api.dto.TenantResponse;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.SystemOnly;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/platform/provisioning")
@RequiredArgsConstructor
@SystemOnly
public class TenantProvisioningController {

    private final GetProvisioningStatusUseCase getProvisioningStatusUseCase;
    private final ProvisionTenantWorkspaceUseCase retryProvisioningUseCase;

    @GetMapping("/tenants/{tenantId}/status")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_PROVISIONING_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<ProvisioningStatusResponse> status(@PathVariable UUID tenantId) {
        return ApiResponse.ok(getProvisioningStatusUseCase.execute(tenantId));
    }

    @PostMapping("/tenants/{tenantId}/retry")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_PROVISIONING_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<TenantResponse> retry(@PathVariable UUID tenantId) {
        return ApiResponse.ok(TenantResponse.from(retryProvisioningUseCase.execute(tenantId)));
    }
}
