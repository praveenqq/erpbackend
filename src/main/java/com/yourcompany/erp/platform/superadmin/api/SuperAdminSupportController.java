package com.yourcompany.erp.platform.superadmin.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.superadmin.api.dto.StartSupportSessionRequest;
import com.yourcompany.erp.platform.superadmin.application.SuperAdminSupportService;
import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.SupportSessionJpaEntity;
import com.yourcompany.erp.security.currentuser.CurrentUserProvider;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.SystemOnly;
import jakarta.validation.Valid;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/super-admin/support")
@RequiredArgsConstructor
@SystemOnly
public class SuperAdminSupportController {

    private final SuperAdminSupportService supportService;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping("/tenants/{tenantId}/sessions")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_IMPERSONATE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<SupportSessionResponse> start(@PathVariable UUID tenantId,
                                                     @Valid @RequestBody StartSupportSessionRequest request) {
        var user = currentUserProvider.getCurrentUser().orElseThrow();
        var session = supportService.startSession(user.userId(), tenantId, request.getMode(),
                request.getReason(), request.isCustomerConsent(), user.permissions());
        return ApiResponse.ok(SupportSessionResponse.from(session), "Support session started");
    }

    @PostMapping("/sessions/{sessionId}/end")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_IMPERSONATE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<SupportSessionResponse> end(@PathVariable UUID sessionId) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(SupportSessionResponse.from(supportService.endSession(sessionId, actor)));
    }

    @GetMapping("/tenants/{tenantId}/sessions")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_IMPERSONATE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<List<SupportSessionResponse>> active(@PathVariable UUID tenantId) {
        return ApiResponse.ok(supportService.getActiveSessions(tenantId).stream()
                .map(SupportSessionResponse::from).toList());
    }

    @Value
    @Builder
    static class SupportSessionResponse {
        UUID id;
        UUID tenantId;
        String mode;
        String status;
        String reason;
        Instant expiresAt;

        static SupportSessionResponse from(SupportSessionJpaEntity entity) {
            return SupportSessionResponse.builder()
                    .id(entity.getId())
                    .tenantId(entity.getTargetTenantId())
                    .mode(entity.getMode())
                    .status(entity.getStatus())
                    .reason(entity.getReason())
                    .expiresAt(entity.getExpiresAt())
                    .build();
        }
    }
}
