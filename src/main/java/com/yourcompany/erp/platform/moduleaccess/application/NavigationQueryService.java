package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.platform.moduleaccess.api.dto.NavigationItemResponse;
import com.yourcompany.erp.platform.moduleaccess.api.dto.NavigationResponse;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleType;
import com.yourcompany.erp.platform.provisioning.internal.ProvisioningInternalApi;
import com.yourcompany.erp.security.currentuser.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NavigationQueryService {

    private final ModuleEntitlementQueryService moduleEntitlementQueryService;
    private final TechnicalModuleRegistry moduleRegistry;
    private final ProvisioningInternalApi provisioningInternalApi;
    private final CurrentUserProvider currentUserProvider;

    @Transactional(readOnly = true)
    public NavigationResponse buildNavigation(UUID tenantId) {
        Set<String> userPermissions = currentUserProvider.getCurrentUser()
                .map(u -> u.permissions())
                .orElse(Set.of());
        boolean setupComplete = provisioningInternalApi.isMinimumSetupComplete(tenantId);
        var setupProgress = provisioningInternalApi.getSetupProgress(tenantId);

        List<NavigationItemResponse> items = new ArrayList<>();
        for (var view : moduleEntitlementQueryService.getModuleViews(tenantId)) {
            if (!view.canAccess()) {
                continue;
            }
            if (!ModulePermissionMapper.hasViewPermission(view.moduleCode(), userPermissions)) {
                continue;
            }
            var definition = moduleRegistry.find(view.moduleCode()).orElse(null);
            boolean blockedBySetup = !setupComplete && provisioningInternalApi.requiresSetupForModule(view.moduleCode());
            items.add(NavigationItemResponse.builder()
                    .moduleCode(view.moduleCode())
                    .label(definition != null ? definition.name() : view.moduleCode().name())
                    .moduleType(definition != null ? definition.type() : ModuleType.OPERATIONS)
                    .routePath("/" + view.moduleCode().name().toLowerCase().replace('_', '-'))
                    .visible(true)
                    .accessible(!blockedBySetup)
                    .blockedReason(blockedBySetup ? "SETUP_INCOMPLETE" : null)
                    .entitlementStatus(view.entitlementStatus())
                    .build());
        }
        items.sort(Comparator.comparing(NavigationItemResponse::getModuleType)
                .thenComparing(i -> i.getLabel()));
        return NavigationResponse.builder()
                .items(items)
                .setupProgressPercent(setupProgress.setupProgressPercent())
                .minimumSetupComplete(setupComplete)
                .build();
    }
}
