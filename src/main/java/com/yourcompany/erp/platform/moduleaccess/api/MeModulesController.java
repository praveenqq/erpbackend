package com.yourcompany.erp.platform.moduleaccess.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.moduleaccess.api.dto.MeModulesResponse;
import com.yourcompany.erp.platform.moduleaccess.api.dto.NavigationResponse;
import com.yourcompany.erp.platform.moduleaccess.application.FeatureEntitlementService;
import com.yourcompany.erp.platform.moduleaccess.application.ModuleEntitlementQueryService;
import com.yourcompany.erp.platform.moduleaccess.application.NavigationQueryService;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantFeatureEntitlementJpaEntity;
import com.yourcompany.erp.tenancy.annotation.TenantRequired;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/me")
@RequiredArgsConstructor
@TenantRequired
public class MeModulesController {

    private final ModuleEntitlementQueryService queryService;
    private final FeatureEntitlementService featureEntitlementService;
    private final NavigationQueryService navigationQueryService;

    @GetMapping("/modules")
    public ApiResponse<MeModulesResponse> modules() {
        UUID tenantId = TenantContextHolder.tenantId();
        return ApiResponse.ok(MeModulesResponse.from(queryService.getModuleViews(tenantId)));
    }

    @GetMapping("/features")
    public ApiResponse<List<TenantFeatureEntitlementJpaEntity>> features() {
        UUID tenantId = TenantContextHolder.tenantId();
        return ApiResponse.ok(featureEntitlementService.listForTenant(tenantId));
    }

    @GetMapping("/navigation")
    public ApiResponse<NavigationResponse> navigation() {
        UUID tenantId = TenantContextHolder.tenantId();
        return ApiResponse.ok(navigationQueryService.buildNavigation(tenantId));
    }
}
