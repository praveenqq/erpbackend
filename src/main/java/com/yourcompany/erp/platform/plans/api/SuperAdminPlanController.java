package com.yourcompany.erp.platform.plans.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.plans.api.dto.*;
import com.yourcompany.erp.platform.plans.application.PlanQueryService;
import com.yourcompany.erp.platform.plans.application.PlanService;
import com.yourcompany.erp.platform.plans.domain.Plan;
import com.yourcompany.erp.platform.plans.internal.PlanInternalApi;
import com.yourcompany.erp.security.currentuser.CurrentUserProvider;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.SystemOnly;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/super-admin/plans")
@RequiredArgsConstructor
@SystemOnly
public class SuperAdminPlanController {

    private final PlanService planService;
    private final PlanQueryService planQueryService;
    private final PlanInternalApi planInternalApi;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.PLAN_CREATE + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<PlanResponse> create(@Valid @RequestBody CreatePlanRequest request) {
        UUID actor = actorId();
        Plan plan = planService.create(request.getCode(), request.getName(), request.getDescription(),
                request.getPlanType(), request.getVisibility(), request.getTrialDays(), actor);
        return ApiResponse.ok(PlanResponse.from(plan));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.PLAN_UPDATE + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<PlanResponse> update(@PathVariable UUID id, @Valid @RequestBody UpdatePlanRequest request) {
        Plan plan = planService.update(id, request.getName(), request.getDescription(),
                request.getVisibility(), request.getTrialDays(), actorId());
        return ApiResponse.ok(PlanResponse.from(plan));
    }

    @PostMapping("/{id}/versions")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.PLAN_UPDATE + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<PlanResponse> createVersion(@PathVariable UUID id) {
        planService.createVersion(id, actorId());
        var entity = planService.requireEntity(id);
        return ApiResponse.ok(PlanResponse.fromPublic(entity, planInternalApi.getActivePlanVersion(entity.getCode())));
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.PLAN_PUBLISH + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<PlanResponse> publish(@PathVariable UUID id) {
        return ApiResponse.ok(PlanResponse.from(planService.publish(id, actorId())));
    }

    @PostMapping("/{id}/deprecate")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.PLAN_DEPRECATE + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<PlanResponse> deprecate(@PathVariable UUID id, @RequestBody(required = false) ReasonRequest request) {
        String reason = request != null ? request.getReason() : null;
        return ApiResponse.ok(PlanResponse.from(planService.deprecate(id, actorId(), reason)));
    }

    @PostMapping("/{id}/archive")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.PLAN_DEPRECATE + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<PlanResponse> archive(@PathVariable UUID id, @RequestBody(required = false) ReasonRequest request) {
        String reason = request != null ? request.getReason() : null;
        return ApiResponse.ok(PlanResponse.from(planService.archive(id, actorId(), reason)));
    }

    @PostMapping("/{id}/prices")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.PLAN_PRICE_MANAGE + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<Void> addPrice(@PathVariable UUID id, @Valid @RequestBody PlanPriceRequest request) {
        planService.addPrice(id, request.getVersion(), request.getCurrency(), request.getBillingCycle(),
                request.getAmount(), request.getCountryCode(), request.isTaxInclusive(), actorId());
        return ApiResponse.ok(null);
    }

    @PostMapping("/{id}/limits")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.PLAN_LIMIT_MANAGE + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<Void> configureLimits(@PathVariable UUID id, @Valid @RequestBody ConfigurePlanLimitsRequest request) {
        planService.configureLimits(id, request.getVersion(), request.getLimits(), actorId());
        return ApiResponse.ok(null);
    }

    @PostMapping("/{id}/module-entitlements")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.PLAN_ENTITLEMENT_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<Void> configureModules(@PathVariable UUID id, @Valid @RequestBody PlanEntitlementRequest request) {
        planService.configureModules(id, request.getVersion(), request.getModules(), actorId());
        return ApiResponse.ok(null);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.PLAN_VIEW_INTERNAL + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<List<PlanResponse>> list() {
        return ApiResponse.ok(planQueryService.listInternalPlans().stream()
                .map(e -> PlanResponse.fromPublic(e, planInternalApi.getActivePlanVersion(e.getCode())))
                .toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.PLAN_VIEW_INTERNAL + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<PlanResponse> get(@PathVariable UUID id) {
        var entity = planService.requireEntity(id);
        return ApiResponse.ok(PlanResponse.fromPublic(entity, planInternalApi.getActivePlanVersion(entity.getCode())));
    }

    private UUID actorId() {
        return currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
    }
}
