package com.yourcompany.erp.platform.superadmin.api;

import com.yourcompany.erp.platform.audit.internal.AuditInternalApi;
import com.yourcompany.erp.common.pagination.PageResponse;
import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.superadmin.application.SuperAdminAuditQueryService;
import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.SuperAdminActionJpaEntity;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.SystemOnly;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/v1/super-admin/audit")
@RequiredArgsConstructor
@SystemOnly
public class SuperAdminAuditController {

    private final SuperAdminAuditQueryService auditQueryService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_AUDIT_READ + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<PageResponse<SuperAdminActionResponse>> search(
            @RequestParam(required = false) UUID tenantId,
            @RequestParam(required = false) String actionType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        var result = auditQueryService.searchSuperAdminActions(tenantId, actionType, pageable);
        return ApiResponse.ok(new PageResponse<>(
                result.getContent().stream().map(SuperAdminActionResponse::from).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages()));
    }

    @GetMapping("/tenants/{tenantId}")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_AUDIT_READ + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<PageResponse<TenantAuditLogResponse>> tenantAudit(
            @PathVariable UUID tenantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        var result = auditQueryService.searchTenantAudit(tenantId, pageable);
        return ApiResponse.ok(new PageResponse<>(
                result.getContent().stream().map(TenantAuditLogResponse::from).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages()));
    }

    @Value
    @Builder
    static class TenantAuditLogResponse {
        UUID id;
        UUID tenantId;
        UUID userId;
        String action;
        String entityType;
        UUID entityId;
        Instant createdAt;
        String details;

        static TenantAuditLogResponse from(AuditInternalApi.AuditEntrySnapshot entity) {
            return TenantAuditLogResponse.builder()
                    .id(entity.id())
                    .tenantId(entity.tenantId())
                    .userId(entity.userId())
                    .action(entity.action())
                    .entityType(entity.entityType())
                    .entityId(entity.entityId())
                    .createdAt(entity.createdAt())
                    .details(entity.details())
                    .build();
        }
    }

    @Value
    @Builder
    static class SuperAdminActionResponse {
        UUID id;
        UUID actorUserId;
        String actionType;
        UUID targetTenantId;
        String reason;
        Instant createdAt;

        static SuperAdminActionResponse from(SuperAdminActionJpaEntity entity) {
            return SuperAdminActionResponse.builder()
                    .id(entity.getId())
                    .actorUserId(entity.getActorUserId())
                    .actionType(entity.getActionType())
                    .targetTenantId(entity.getTargetTenantId())
                    .reason(entity.getReason())
                    .createdAt(entity.getCreatedAt())
                    .build();
        }
    }
}
