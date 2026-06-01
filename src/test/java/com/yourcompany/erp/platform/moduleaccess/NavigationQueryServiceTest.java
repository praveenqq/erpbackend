package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.provisioning.application.dto.TenantSetupProgressView;
import com.yourcompany.erp.platform.provisioning.internal.ProvisioningInternalApi;
import com.yourcompany.erp.security.currentuser.CurrentUserProvider;
import com.yourcompany.erp.security.currentuser.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NavigationQueryServiceTest {

    @Mock
    private ModuleEntitlementQueryService moduleEntitlementQueryService;
    @Mock
    private ProvisioningInternalApi provisioningInternalApi;
    @Mock
    private CurrentUserProvider currentUserProvider;

    private final TechnicalModuleRegistry moduleRegistry = new TechnicalModuleRegistry();
    private NavigationQueryService navigationQueryService;

    private final UUID tenantId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        navigationQueryService = new NavigationQueryService(
                moduleEntitlementQueryService,
                moduleRegistry,
                provisioningInternalApi,
                currentUserProvider);
        when(provisioningInternalApi.isMinimumSetupComplete(tenantId)).thenReturn(false);
        when(provisioningInternalApi.getSetupProgress(tenantId)).thenReturn(
                TenantSetupProgressView.of(40, List.of(), List.of(), List.of()));
        when(currentUserProvider.getCurrentUser()).thenReturn(java.util.Optional.of(
                new CurrentUser(UUID.randomUUID(), tenantId, UUID.randomUUID(), Set.of("EXPENSE_APPROVE"))));
    }

    @Test
    void includesBlockedModulesWithReasonWhenUserHasPermission() {
        when(moduleEntitlementQueryService.getModuleViews(tenantId)).thenReturn(List.of(
                new ModuleEntitlementQueryService.ModuleAccessView(
                        ModuleCode.EXPENSES,
                        false,
                        "SETUP_INCOMPLETE",
                        "Complete company setup before accessing this module",
                        "ENABLED",
                        "FULL",
                        "PLAN",
                        List.of())));

        var response = navigationQueryService.buildNavigation(tenantId);

        assertThat(response.getItems()).hasSize(1);
        var item = response.getItems().get(0);
        assertThat(item.getCode()).isEqualTo("EXPENSES");
        assertThat(item.getPath()).isEqualTo("/modules/expenses");
        assertThat(item.isEnabled()).isFalse();
        assertThat(item.getBlockedReason()).isEqualTo("SETUP_INCOMPLETE");
        assertThat(item.getReasonMessage()).contains("setup");
    }

    @Test
    void hidesModulesWithoutViewPermission() {
        when(currentUserProvider.getCurrentUser()).thenReturn(java.util.Optional.of(
                new CurrentUser(UUID.randomUUID(), tenantId, UUID.randomUUID(), Set.of())));
        when(moduleEntitlementQueryService.getModuleViews(tenantId)).thenReturn(List.of(
                new ModuleEntitlementQueryService.ModuleAccessView(
                        ModuleCode.EXPENSES,
                        true,
                        "ALLOWED",
                        null,
                        "ENABLED",
                        "FULL",
                        "PLAN",
                        List.of())));

        var response = navigationQueryService.buildNavigation(tenantId);

        assertThat(response.getItems()).isEmpty();
    }

    @Test
    void excludesContainerModulesFromNavigation() {
        when(moduleEntitlementQueryService.getModuleViews(tenantId)).thenReturn(List.of(
                new ModuleEntitlementQueryService.ModuleAccessView(
                        ModuleCode.HCM,
                        true,
                        "ALLOWED",
                        null,
                        "ENABLED",
                        "FULL",
                        "PLAN",
                        List.of()),
                new ModuleEntitlementQueryService.ModuleAccessView(
                        ModuleCode.FINANCE,
                        true,
                        "ALLOWED",
                        null,
                        "ENABLED",
                        "FULL",
                        "PLAN",
                        List.of())));

        var response = navigationQueryService.buildNavigation(tenantId);

        assertThat(response.getItems()).isEmpty();
    }
}
