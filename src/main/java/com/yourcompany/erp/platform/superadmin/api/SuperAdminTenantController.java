package com.yourcompany.erp.platform.superadmin.api;

import com.yourcompany.erp.common.pagination.PageResponse;
import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.superadmin.api.dto.UpdateTenantStatusRequest;
import com.yourcompany.erp.platform.superadmin.application.SuperAdminTenant360QueryService;
import com.yourcompany.erp.platform.superadmin.application.SuperAdminTenantService;
import com.yourcompany.erp.platform.superadmin.infrastructure.projection.Tenant360Snapshot;
import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.TenantStatusHistoryJpaEntity;
import com.yourcompany.erp.platform.tenants.api.dto.TenantResponse;
import com.yourcompany.erp.platform.tenants.api.dto.TenantSummaryResponse;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import com.yourcompany.erp.security.currentuser.CurrentUserProvider;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.SystemOnly;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/super-admin/tenants")
@RequiredArgsConstructor
@SystemOnly
public class SuperAdminTenantController {

    private final SuperAdminTenantService tenantService;
    private final SuperAdminTenant360QueryService tenant360QueryService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_TENANT_READ + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<PageResponse<TenantResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) TenantStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        var result = tenantService.list(q, status, pageable);
        return ApiResponse.ok(new PageResponse<>(
                result.getContent().stream().map(TenantResponse::from).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages()));
    }

    @GetMapping("/{tenantId}")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_TENANT_READ + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<TenantResponse> get(@PathVariable UUID tenantId) {
        return ApiResponse.ok(TenantResponse.from(tenantService.getDetail(tenantId)));
    }

    @GetMapping("/{tenantId}/summary")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_TENANT_READ + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<TenantSummaryResponse> summary(@PathVariable UUID tenantId) {
        return ApiResponse.ok(TenantSummaryResponse.from(tenantService.getSummary(tenantId)));
    }

    @GetMapping("/{tenantId}/360")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_TENANT_READ + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<Tenant360Snapshot> tenant360(@PathVariable UUID tenantId) {
        return ApiResponse.ok(tenant360QueryService.getTenant360(tenantId));
    }

    @PatchMapping("/{tenantId}/status")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_TENANT_WRITE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<TenantResponse> updateStatus(@PathVariable UUID tenantId,
                                                  @Valid @RequestBody UpdateTenantStatusRequest request) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(TenantResponse.from(
                tenantService.updateStatus(tenantId, request.getStatus(), request.getReason(), actor)));
    }

    @GetMapping("/{tenantId}/status-history")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_TENANT_READ + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<PageResponse<TenantStatusHistoryResponse>> statusHistory(
            @PathVariable UUID tenantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        var result = tenantService.getStatusHistory(tenantId, pageable);
        return ApiResponse.ok(new PageResponse<>(
                result.getContent().stream().map(TenantStatusHistoryResponse::from).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages()));
    }
}
