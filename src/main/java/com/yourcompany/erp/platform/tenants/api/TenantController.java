package com.yourcompany.erp.platform.tenants.api;

import com.yourcompany.erp.common.pagination.PageResponse;
import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.tenants.api.dto.*;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.tenants.application.TenantService;
import com.yourcompany.erp.platform.tenants.application.readmodel.TenantSummaryQueryService;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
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
@RequestMapping("/v1/platform/tenants")
@RequiredArgsConstructor
@SystemOnly
public class TenantController {

    private final TenantService tenantService;
    private final TenantSummaryQueryService tenantSummaryQueryService;

    @GetMapping
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_VIEW + "') or hasAuthority('" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<PageResponse<TenantResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) TenantStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        var result = tenantService.search(q, status, pageable);
        return ApiResponse.ok(new PageResponse<>(
                result.getContent().stream().map(TenantResponse::from).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_VIEW + "') or hasAuthority('" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<TenantResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(TenantResponse.from(tenantService.getById(id)));
    }

    @GetMapping("/{id}/summary")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_VIEW + "') or hasAuthority('" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<TenantSummaryResponse> getSummary(@PathVariable UUID id) {
        return ApiResponse.ok(TenantSummaryResponse.from(tenantSummaryQueryService.getSummary(id)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_CREATE + "')")
    public ApiResponse<TenantResponse> create(@Valid @RequestBody CreateTenantRequest request) {
        var tenant = tenantService.create(
                request.getLegalName(), request.getDisplayName(), request.getSlug(), request.getType(),
                request.getCountryCode(), request.getDefaultCurrency(),
                request.getDefaultTimezone(), request.getDefaultLocale(),
                request.getPrimaryContactEmail(), request.getPlanCode(), request.getIdempotencyKey());
        return ApiResponse.ok(TenantResponse.from(tenant), "Tenant created");
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_UPDATE + "')")
    public ApiResponse<TenantResponse> updateProfile(@PathVariable UUID id,
                                                     @Valid @RequestBody UpdateTenantProfileRequest request) {
        var tenant = tenantService.updateProfile(id, request.getLegalName(), request.getDisplayName(),
                request.getIndustry(), request.getCompanySize(),
                request.getPrimaryContactName(), request.getPrimaryContactEmail(),
                request.getPrimaryContactPhone(), request.getTechnicalContactName(),
                request.getTechnicalContactEmail(), request.getTechnicalContactPhone());
        return ApiResponse.ok(TenantResponse.from(tenant), "Tenant updated");
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_ACTIVATE + "')")
    public ApiResponse<TenantResponse> activate(@PathVariable UUID id) {
        return ApiResponse.ok(TenantResponse.from(tenantService.activate(id)), "Tenant activated");
    }

    @PostMapping("/{id}/suspend")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_SUSPEND + "')")
    public ApiResponse<TenantResponse> suspend(@PathVariable UUID id,
                                             @Valid @RequestBody ReasonRequest request) {
        return ApiResponse.ok(TenantResponse.from(tenantService.suspend(id, request.getReason())),
                "Tenant suspended");
    }

    @PostMapping("/{id}/resume")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_SUSPEND + "')")
    public ApiResponse<TenantResponse> resume(@PathVariable UUID id) {
        return ApiResponse.ok(TenantResponse.from(tenantService.resume(id)), "Tenant resumed");
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_CANCEL + "')")
    public ApiResponse<TenantResponse> cancel(@PathVariable UUID id,
                                              @Valid @RequestBody ReasonRequest request) {
        return ApiResponse.ok(TenantResponse.from(tenantService.cancel(id, request.getReason())),
                "Tenant cancelled");
    }

    @PostMapping("/{id}/archive")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_ARCHIVE + "')")
    public ApiResponse<TenantResponse> archive(@PathVariable UUID id) {
        return ApiResponse.ok(TenantResponse.from(tenantService.archive(id)), "Tenant archived");
    }

    @PatchMapping("/{id}/owner")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_UPDATE + "')")
    public ApiResponse<TenantResponse> changeOwner(@PathVariable UUID id,
                                                   @Valid @RequestBody ChangeOwnerRequest request) {
        return ApiResponse.ok(TenantResponse.from(tenantService.changeOwner(id, request.getOwnerUserId())));
    }

    @GetMapping("/{id}/health")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_VIEW + "') or hasAuthority('" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<TenantHealthResponse> health(@PathVariable UUID id) {
        return ApiResponse.ok(TenantHealthResponse.from(tenantService.getHealth(id)));
    }

    @GetMapping("/{id}/usage")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_VIEW + "') or hasAuthority('" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<TenantUsageResponse> usage(@PathVariable UUID id) {
        return ApiResponse.ok(TenantUsageResponse.from(tenantService.getUsage(id)));
    }

    @GetMapping("/{id}/modules")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_VIEW + "') or hasAuthority('" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<TenantModulesResponse> modules(@PathVariable UUID id) {
        return ApiResponse.ok(TenantModulesResponse.from(tenantService.getModules(id)));
    }

    @PostMapping("/{id}/modules/{moduleCode}/enable")
    @PreAuthorize("hasAuthority('" + PermissionCode.MODULE_ENABLE + "')")
    public ApiResponse<Void> enableModule(@PathVariable UUID id,
                                          @PathVariable ModuleCode moduleCode,
                                          @RequestBody(required = false) TenantModuleOverrideRequest request) {
        boolean override = request != null && request.isEnterpriseOverride();
        String reason = request != null ? request.getReason() : null;
        tenantService.enableModule(id, moduleCode, override, reason);
        return ApiResponse.ok(null, "Module enabled");
    }

    @PostMapping("/{id}/modules/{moduleCode}/disable")
    @PreAuthorize("hasAuthority('" + PermissionCode.MODULE_ENABLE + "')")
    public ApiResponse<Void> disableModule(@PathVariable UUID id,
                                           @PathVariable ModuleCode moduleCode,
                                           @Valid @RequestBody TenantModuleOverrideRequest request) {
        tenantService.disableModule(id, moduleCode, request.getReason());
        return ApiResponse.ok(null, "Module disabled");
    }

    @GetMapping("/{id}/subscription")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_VIEW + "') or hasAuthority('" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<TenantSubscriptionResponse> subscription(@PathVariable UUID id) {
        return ApiResponse.ok(TenantSubscriptionResponse.from(tenantService.getSubscription(id)));
    }

    @GetMapping("/{id}/audit")
    @PreAuthorize("hasAuthority('" + PermissionCode.TENANT_VIEW + "') or hasAuthority('" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<PageResponse<TenantAuditResponse>> audit(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        var result = tenantService.getAudit(id, pageable);
        return ApiResponse.ok(new PageResponse<>(
                result.getContent().stream().map(TenantAuditResponse::from).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages()));
    }
}
