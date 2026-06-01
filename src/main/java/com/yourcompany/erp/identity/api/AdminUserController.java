package com.yourcompany.erp.identity.api;

import com.yourcompany.erp.common.pagination.PageResponse;
import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.identity.api.dto.CreateUserRequest;
import com.yourcompany.erp.identity.api.dto.DeactivateUserRequest;
import com.yourcompany.erp.identity.api.dto.UpdateUserAccessRequest;
import com.yourcompany.erp.identity.api.dto.UserDetailResponse;
import com.yourcompany.erp.identity.api.dto.UserResponse;
import com.yourcompany.erp.identity.application.TenantUserAdminService;
import com.yourcompany.erp.security.currentuser.CurrentUserProvider;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.TenantRequired;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/admin/users")
@RequiredArgsConstructor
@TenantRequired
public class AdminUserController {

    private final TenantUserAdminService userAdminService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.USER_VIEW + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<PageResponse<UserResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        UUID tenantId = TenantContextHolder.tenantId();
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ApiResponse.ok(userAdminService.list(tenantId, q, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.USER_VIEW + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<UserDetailResponse> get(@PathVariable UUID id) {
        UUID tenantId = TenantContextHolder.tenantId();
        return ApiResponse.ok(userAdminService.getDetail(tenantId, id));
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.USER_MANAGE + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        UUID tenantId = TenantContextHolder.tenantId();
        UUID actorId = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(userAdminService.create(tenantId, request, actorId), "User created");
    }

    @PatchMapping("/{id}/access")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.USER_MANAGE + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<UserResponse> updateAccess(@PathVariable UUID id,
                                                  @Valid @RequestBody UpdateUserAccessRequest request) {
        UUID tenantId = TenantContextHolder.tenantId();
        UUID actorId = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(userAdminService.updateAccess(tenantId, id, request, actorId), "User access updated");
    }

    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.USER_MANAGE + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<UserResponse> deactivate(@PathVariable UUID id,
                                                @Valid @RequestBody DeactivateUserRequest request) {
        UUID tenantId = TenantContextHolder.tenantId();
        UUID actorId = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(userAdminService.deactivate(tenantId, id, request.getReason(), actorId),
                "User deactivated");
    }
}
