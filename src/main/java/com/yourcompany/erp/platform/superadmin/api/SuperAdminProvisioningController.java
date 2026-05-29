package com.yourcompany.erp.platform.superadmin.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.provisioning.internal.ProvisioningInternalApi;
import com.yourcompany.erp.platform.superadmin.application.SuperAdminProvisioningService;
import com.yourcompany.erp.platform.tenants.api.dto.ReasonRequest;
import com.yourcompany.erp.security.currentuser.CurrentUserProvider;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.SystemOnly;
import jakarta.validation.Valid;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/super-admin/tenants/{tenantId}/provisioning")
@RequiredArgsConstructor
@SystemOnly
public class SuperAdminProvisioningController {

    private final SuperAdminProvisioningService provisioningService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_PROVISIONING_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<ProvisioningStatusResponse> status(@PathVariable UUID tenantId) {
        return ApiResponse.ok(ProvisioningStatusResponse.from(provisioningService.getStatus(tenantId)));
    }

    @PostMapping("/retry")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_PROVISIONING_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<ProvisioningStatusResponse> retry(@PathVariable UUID tenantId,
                                                         @Valid @RequestBody ReasonRequest request) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(ProvisioningStatusResponse.from(
                provisioningService.retry(tenantId, actor, request.getReason())));
    }

    @Value
    @Builder
    static class ProvisioningStatusResponse {
        UUID tenantId;
        String status;
        String currentStep;
        int attemptCount;
        String lastError;

        static ProvisioningStatusResponse from(ProvisioningInternalApi.ProvisioningJobSnapshot job) {
            return ProvisioningStatusResponse.builder()
                    .tenantId(job.tenantId())
                    .status(job.status().name())
                    .currentStep(job.currentStep() != null ? job.currentStep().name() : null)
                    .attemptCount(job.attemptCount())
                    .lastError(job.lastError())
                    .build();
        }
    }
}
