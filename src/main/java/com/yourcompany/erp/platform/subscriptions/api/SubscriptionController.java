package com.yourcompany.erp.platform.subscriptions.api;

import com.yourcompany.erp.common.pagination.PageResponse;
import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.subscriptions.api.dto.*;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionLifecycleService;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionService;
import com.yourcompany.erp.platform.subscriptions.application.usecase.GetSubscriptionEntitlementsUseCase;
import com.yourcompany.erp.platform.subscriptions.application.usecase.GetSubscriptionHistoryUseCase;
import com.yourcompany.erp.platform.subscriptions.application.usecase.GetSubscriptionUsageUseCase;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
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
@RequestMapping("/v1/platform/subscriptions")
@RequiredArgsConstructor
@SystemOnly
public class SubscriptionController {

    private final SubscriptionLifecycleService lifecycleService;
    private final SubscriptionService subscriptionService;
    private final GetSubscriptionHistoryUseCase historyUseCase;
    private final GetSubscriptionEntitlementsUseCase entitlementsUseCase;
    private final GetSubscriptionUsageUseCase usageUseCase;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping("/trial")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_CREATE + "')")
    public ApiResponse<SubscriptionResponse> startTrial(@Valid @RequestBody CreateSubscriptionRequest request) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        int days = request.getTrialDays() != null ? request.getTrialDays() : 14;
        Subscription sub = lifecycleService.startTrial(request.getTenantId(), request.getPlanId(), days, actor);
        return ApiResponse.ok(SubscriptionResponse.from(sub), "Trial started");
    }

    @PostMapping
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_CREATE + "')")
    public ApiResponse<SubscriptionResponse> create(@Valid @RequestBody CreateSubscriptionRequest request) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        Subscription sub = lifecycleService.create(request.getTenantId(), request.getPlanId(), actor);
        return ApiResponse.ok(SubscriptionResponse.from(sub), "Subscription created");
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_VIEW + "')")
    public ApiResponse<SubscriptionResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(SubscriptionResponse.from(lifecycleService.getById(id)));
    }

    @GetMapping("/tenants/{tenantId}/current")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_VIEW + "')")
    public ApiResponse<SubscriptionResponse> getByTenant(@PathVariable UUID tenantId) {
        Subscription sub = subscriptionService.getCurrent(tenantId);
        if (sub == null) {
            return ApiResponse.ok(null, "No subscription");
        }
        return ApiResponse.ok(SubscriptionResponse.from(sub));
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_VIEW + "')")
    public ApiResponse<PageResponse<SubscriptionHistoryResponse>> history(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        var result = historyUseCase.execute(id, pageable);
        return ApiResponse.ok(new PageResponse<>(
                result.getContent().stream().map(SubscriptionHistoryResponse::from).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages()));
    }

    @GetMapping("/{id}/entitlements")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_VIEW + "')")
    public ApiResponse<java.util.List<SubscriptionEntitlementResponse>> entitlements(@PathVariable UUID id) {
        return ApiResponse.ok(entitlementsUseCase.execute(id).stream()
                .map(SubscriptionEntitlementResponse::from).toList());
    }

    @GetMapping("/{id}/usage")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_VIEW + "')")
    public ApiResponse<java.util.List<SubscriptionUsageResponse>> usage(@PathVariable UUID id) {
        return ApiResponse.ok(usageUseCase.execute(id).stream()
                .map(SubscriptionUsageResponse::from).toList());
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_ACTIVATE + "')")
    public ApiResponse<SubscriptionResponse> activate(@PathVariable UUID id) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(SubscriptionResponse.from(lifecycleService.activate(id, actor)));
    }

    @PatchMapping("/{id}/renew")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_MANAGE + "')")
    public ApiResponse<SubscriptionResponse> renew(@PathVariable UUID id) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(SubscriptionResponse.from(lifecycleService.renew(id, actor)));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_CANCEL + "')")
    public ApiResponse<SubscriptionResponse> cancel(@PathVariable UUID id,
                                                    @Valid @RequestBody SubscriptionReasonRequest request) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(SubscriptionResponse.from(
                lifecycleService.cancel(id, request.getReason(), request.isImmediate(), actor)));
    }

    @PatchMapping("/{id}/cancel-at-period-end")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_CANCEL + "')")
    public ApiResponse<SubscriptionResponse> cancelAtPeriodEnd(@PathVariable UUID id) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(SubscriptionResponse.from(
                lifecycleService.cancel(id, "Cancel at period end", false, actor)));
    }

    @PatchMapping("/{id}/suspend")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_SUSPEND + "')")
    public ApiResponse<SubscriptionResponse> suspend(@PathVariable UUID id,
                                                     @Valid @RequestBody SubscriptionReasonRequest request) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(SubscriptionResponse.from(lifecycleService.suspend(id, request.getReason(), actor)));
    }

    @PatchMapping("/{id}/resume")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_RESUME + "')")
    public ApiResponse<SubscriptionResponse> resume(@PathVariable UUID id) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(SubscriptionResponse.from(lifecycleService.resume(id, actor)));
    }

    @PatchMapping("/{id}/change-plan")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_CHANGE_PLAN + "')")
    public ApiResponse<SubscriptionResponse> changePlan(@PathVariable UUID id,
                                                        @Valid @RequestBody ChangePlanRequest request) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        return ApiResponse.ok(SubscriptionResponse.from(
                lifecycleService.changePlan(id, request.getNewPlanId(), actor, request.getReason())));
    }

    @GetMapping("/{id}/addons")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_VIEW + "') or hasAuthority('" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<java.util.List<SubscriptionAddonResponse>> listAddons(@PathVariable UUID id) {
        return ApiResponse.ok(lifecycleService.listAddons(id).stream()
                .map(SubscriptionAddonResponse::from)
                .toList());
    }

    @PostMapping("/{id}/addons")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_MANAGE + "')")
    public ApiResponse<SubscriptionAddonResponse> addAddon(@PathVariable UUID id,
                                                           @Valid @RequestBody AddSubscriptionAddonRequest request) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        var addon = lifecycleService.addAddon(id, request.getAddonCode(), request.getName(),
                request.getModuleCode(), request.getQuantity(), actor);
        return ApiResponse.ok(SubscriptionAddonResponse.from(addon), "Add-on added");
    }

    @DeleteMapping("/{id}/addons/{addonId}")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_MANAGE + "')")
    public ApiResponse<Void> removeAddon(@PathVariable UUID id, @PathVariable UUID addonId) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        lifecycleService.removeAddon(id, addonId, actor);
        return ApiResponse.ok(null, "Add-on removed");
    }

    @PostMapping("/{id}/recalculate-entitlements")
    @PreAuthorize("hasAuthority('" + PermissionCode.SUBSCRIPTION_OVERRIDE + "')")
    public ApiResponse<Void> recalculateEntitlements(@PathVariable UUID id) {
        UUID actor = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        lifecycleService.recalculateEntitlements(id, actor);
        return ApiResponse.ok(null, "Entitlements recalculated");
    }
}
