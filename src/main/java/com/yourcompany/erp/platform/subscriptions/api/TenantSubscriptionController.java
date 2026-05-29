package com.yourcompany.erp.platform.subscriptions.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.subscriptions.api.dto.*;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionBillingQueryService;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionService;
import com.yourcompany.erp.platform.subscriptions.application.usecase.GetSubscriptionEntitlementsUseCase;
import com.yourcompany.erp.platform.subscriptions.application.usecase.GetSubscriptionUsageUseCase;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.TenantRequired;
import com.yourcompany.erp.platform.subscriptions.application.TenantPlanUpgradeQueryService;
import com.yourcompany.erp.platform.subscriptions.application.usecase.TenantChangePlanUseCase;
import com.yourcompany.erp.security.currentuser.CurrentUserProvider;
import com.yourcompany.erp.tenancy.guard.TenantAccessGuard;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/platform/tenant/subscription")
@RequiredArgsConstructor
@TenantRequired
public class TenantSubscriptionController {

    private final SubscriptionService subscriptionService;
    private final SubscriptionBillingQueryService billingQueryService;
    private final GetSubscriptionEntitlementsUseCase entitlementsUseCase;
    private final GetSubscriptionUsageUseCase usageUseCase;
    private final TenantAccessGuard tenantAccessGuard;
    private final TenantPlanUpgradeQueryService planUpgradeQueryService;
    private final TenantChangePlanUseCase tenantChangePlanUseCase;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping("/current")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_VIEW + "')")
    public ApiResponse<SubscriptionResponse> current() {
        var tenantId = tenantAccessGuard.requireTenantId();
        Subscription sub = subscriptionService.getCurrent(tenantId);
        if (sub == null) {
            return ApiResponse.ok(null, "No subscription");
        }
        return ApiResponse.ok(SubscriptionResponse.from(sub));
    }

    @GetMapping("/billing")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_VIEW_BILLING + "')")
    public ApiResponse<TenantBillingResponse> billing() {
        var tenantId = tenantAccessGuard.requireTenantId();
        return ApiResponse.ok(TenantBillingResponse.from(billingQueryService.getBillingForTenant(tenantId)));
    }

    @GetMapping("/entitlements")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_VIEW + "')")
    public ApiResponse<java.util.List<SubscriptionEntitlementResponse>> entitlements() {
        var tenantId = tenantAccessGuard.requireTenantId();
        Subscription sub = subscriptionService.getCurrent(tenantId);
        if (sub == null) {
            return ApiResponse.ok(java.util.List.of());
        }
        return ApiResponse.ok(entitlementsUseCase.execute(sub.getId()).stream()
                .map(SubscriptionEntitlementResponse::from).toList());
    }

    @GetMapping("/usage")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_VIEW + "')")
    public ApiResponse<java.util.List<SubscriptionUsageResponse>> usage() {
        var tenantId = tenantAccessGuard.requireTenantId();
        Subscription sub = subscriptionService.getCurrent(tenantId);
        if (sub == null) {
            return ApiResponse.ok(java.util.List.of());
        }
        return ApiResponse.ok(usageUseCase.execute(sub.getId()).stream()
                .map(SubscriptionUsageResponse::from).toList());
    }

    @GetMapping("/available-plans")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_VIEW + "')")
    public ApiResponse<java.util.List<TenantPlanUpgradeQueryService.TenantPlanOption>> availablePlans() {
        var tenantId = tenantAccessGuard.requireTenantId();
        return ApiResponse.ok(planUpgradeQueryService.listAvailablePlans(tenantId));
    }

    @PostMapping("/change-plan")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_CHANGE_PLAN + "')")
    public ApiResponse<SubscriptionResponse> changePlan(@Valid @RequestBody ChangePlanRequest request) {
        var tenantId = tenantAccessGuard.requireTenantId();
        UUID actorId = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        var updated = tenantChangePlanUseCase.execute(tenantId, request.getPlanCode(), actorId, request.getReason());
        return ApiResponse.ok(SubscriptionResponse.from(updated), "Plan change applied");
    }

    @Getter
    @Setter
    public static class ChangePlanRequest {
        @NotBlank
        private String planCode;
        private String reason;
    }
}
