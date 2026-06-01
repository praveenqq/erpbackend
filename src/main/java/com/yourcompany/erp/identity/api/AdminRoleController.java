package com.yourcompany.erp.identity.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.identity.api.dto.CreateRoleRequest;
import com.yourcompany.erp.identity.api.dto.PermissionResponse;
import com.yourcompany.erp.identity.api.dto.RoleDetailResponse;
import com.yourcompany.erp.identity.api.dto.RoleResponse;
import com.yourcompany.erp.identity.api.dto.UpdateRolePermissionsRequest;
import com.yourcompany.erp.identity.application.TenantRoleAdminService;
import com.yourcompany.erp.security.currentuser.CurrentUserProvider;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.TenantRequired;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/admin/roles")
@RequiredArgsConstructor
@TenantRequired
public class AdminRoleController {

    private final TenantRoleAdminService roleAdminService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.ROLE_VIEW + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<List<RoleResponse>> list() {
        UUID tenantId = TenantContextHolder.tenantId();
        return ApiResponse.ok(roleAdminService.list(tenantId));
    }

    @GetMapping("/permissions")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.ROLE_VIEW + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<List<PermissionResponse>> permissions() {
        return ApiResponse.ok(roleAdminService.listPermissions());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.ROLE_VIEW + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<RoleDetailResponse> get(@PathVariable UUID id) {
        UUID tenantId = TenantContextHolder.tenantId();
        return ApiResponse.ok(roleAdminService.getDetail(tenantId, id));
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.ROLE_MANAGE + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<RoleDetailResponse> create(@Valid @RequestBody CreateRoleRequest request) {
        UUID tenantId = TenantContextHolder.tenantId();
        UUID actorId = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(roleAdminService.create(tenantId, request, actorId), "Role created");
    }

    @PatchMapping("/{id}/permissions")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.ROLE_MANAGE + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<RoleDetailResponse> updatePermissions(@PathVariable UUID id,
                                                             @Valid @RequestBody UpdateRolePermissionsRequest request) {
        UUID tenantId = TenantContextHolder.tenantId();
        UUID actorId = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(roleAdminService.updatePermissions(tenantId, id, request, actorId),
                "Role permissions updated");
    }
}
