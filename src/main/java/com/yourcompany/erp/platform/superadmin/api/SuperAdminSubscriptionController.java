package com.yourcompany.erp.platform.superadmin.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.subscriptions.api.dto.SubscriptionResponse;
import com.yourcompany.erp.platform.subscriptions.api.dto.TenantBillingResponse;
import com.yourcompany.erp.platform.superadmin.api.dto.AssignPlanRequest;
import com.yourcompany.erp.platform.superadmin.api.dto.ChangeTenantPlanRequest;
import com.yourcompany.erp.platform.superadmin.api.dto.ExtendTrialRequest;
import com.yourcompany.erp.platform.tenants.api.dto.ReasonRequest;
import com.yourcompany.erp.platform.superadmin.application.SuperAdminSubscriptionService;
import com.yourcompany.erp.security.currentuser.CurrentUserProvider;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.SystemOnly;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/super-admin/tenants/{tenantId}/subscription")
@RequiredArgsConstructor
@SystemOnly
public class SuperAdminSubscriptionController {

    private final SuperAdminSubscriptionService subscriptionService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_SUBSCRIPTION_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<SubscriptionResponse> get(@PathVariable UUID tenantId) {
        return ApiResponse.ok(SubscriptionResponse.from(subscriptionService.getForTenant(tenantId)));
    }

    @GetMapping("/billing")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_BILLING_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<TenantBillingResponse> billing(@PathVariable UUID tenantId) {
        return ApiResponse.ok(TenantBillingResponse.from(subscriptionService.getBilling(tenantId)));
    }

    @PostMapping("/assign")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_SUBSCRIPTION_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<SubscriptionResponse> assignPlan(@PathVariable UUID tenantId,
                                                          @Valid @RequestBody AssignPlanRequest request) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(SubscriptionResponse.from(
                subscriptionService.assignPlan(tenantId, request.getPlanId(), actor)));
    }

    @PatchMapping("/plan")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_SUBSCRIPTION_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<SubscriptionResponse> changePlan(@PathVariable UUID tenantId,
                                                        @Valid @RequestBody ChangeTenantPlanRequest request) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(SubscriptionResponse.from(
                subscriptionService.changePlan(tenantId, request.getNewPlanId(), request.getReason(), actor)));
    }

    @PatchMapping("/trial/extend")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_SUBSCRIPTION_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<SubscriptionResponse> extendTrial(@PathVariable UUID tenantId,
                                                         @Valid @RequestBody ExtendTrialRequest request) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(SubscriptionResponse.from(
                subscriptionService.extendTrial(tenantId, request.getExtraDays(), request.getReason(), actor)));
    }

    @PatchMapping("/suspend")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_SUBSCRIPTION_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<SubscriptionResponse> suspend(@PathVariable UUID tenantId,
                                                     @Valid @RequestBody ReasonRequest request) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(SubscriptionResponse.from(
                subscriptionService.suspend(tenantId, request.getReason(), actor)));
    }

    @PatchMapping("/resume")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_SUBSCRIPTION_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<SubscriptionResponse> resume(@PathVariable UUID tenantId) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(SubscriptionResponse.from(subscriptionService.resume(tenantId, actor)));
    }

    @PostMapping("/recalculate-entitlements")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_DANGEROUS_ACTION + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<SubscriptionResponse> recalculate(@PathVariable UUID tenantId) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(SubscriptionResponse.from(
                subscriptionService.recalculateEntitlements(tenantId, actor)));
    }
}
