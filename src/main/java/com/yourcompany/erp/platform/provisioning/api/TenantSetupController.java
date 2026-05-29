package com.yourcompany.erp.platform.provisioning.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.provisioning.application.TenantSetupWizardService;
import com.yourcompany.erp.platform.provisioning.application.dto.TenantSetupProgressView;
import com.yourcompany.erp.platform.provisioning.domain.TenantSetupStep;
import com.yourcompany.erp.security.currentuser.CurrentUserProvider;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.TenantRequired;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/admin/tenant/setup")
@RequiredArgsConstructor
@TenantRequired
public class TenantSetupController {

    private final TenantSetupWizardService setupWizardService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_VIEW + "')")
    public ApiResponse<TenantSetupProgressView> progress() {
        UUID tenantId = TenantContextHolder.tenantId();
        return ApiResponse.ok(setupWizardService.getProgress(tenantId));
    }

    @PostMapping("/steps/{step}/complete")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_UPDATE + "')")
    public ApiResponse<TenantSetupProgressView> completeStep(@PathVariable TenantSetupStep step) {
        UUID tenantId = TenantContextHolder.tenantId();
        UUID actorId = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(setupWizardService.completeStep(tenantId, step, actorId), "Setup step completed");
    }

    @Getter
    @Setter
    public static class CompleteSetupStepRequest {
        private String note;
    }
}
