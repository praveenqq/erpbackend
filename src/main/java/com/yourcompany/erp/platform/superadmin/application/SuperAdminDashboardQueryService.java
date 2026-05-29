package com.yourcompany.erp.platform.superadmin.application;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleAccessStatus;
import com.yourcompany.erp.platform.moduleaccess.internal.ModuleAccessInternalApi;
import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus;
import com.yourcompany.erp.platform.subscriptions.internal.SubscriptionInternalApi;
import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.SuperAdminActionJpaEntity;
import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.SuperAdminActionRepository;
import com.yourcompany.erp.platform.superadmin.infrastructure.projection.PlatformDashboardSnapshot;
import com.yourcompany.erp.platform.superadmin.infrastructure.projection.PlatformHealthSnapshot;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import com.yourcompany.erp.platform.tenants.internal.TenantInternalApi;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SuperAdminDashboardQueryService {

    private final SuperAdminHealthQueryService healthQueryService;
    private final TenantInternalApi tenantInternalApi;
    private final SubscriptionInternalApi subscriptionInternalApi;
    private final ModuleAccessInternalApi moduleAccessInternalApi;
    private final SuperAdminActionRepository superAdminActionRepository;

    @Transactional(readOnly = true)
    public PlatformDashboardSnapshot getDashboard() {
        PlatformHealthSnapshot health = healthQueryService.getPlatformHealth();
        var tenants = new PlatformDashboardSnapshot.TenantCountsSnapshot(
                tenantInternalApi.countTenants(),
                tenantInternalApi.countByStatus(TenantStatus.ACTIVE),
                tenantInternalApi.countByStatus(TenantStatus.SUSPENDED),
                tenantInternalApi.countByStatus(TenantStatus.PENDING),
                tenantInternalApi.countByStatus(TenantStatus.CANCELLED));
        var subscriptions = new PlatformDashboardSnapshot.SubscriptionCountsSnapshot(
                subscriptionInternalApi.countByStatus(SubscriptionStatus.ACTIVE),
                subscriptionInternalApi.countByStatus(SubscriptionStatus.TRIALING),
                subscriptionInternalApi.countByStatus(SubscriptionStatus.PAST_DUE),
                subscriptionInternalApi.countByStatus(SubscriptionStatus.EXPIRED),
                subscriptionInternalApi.countByStatus(SubscriptionStatus.CANCELLED));
        Map<String, Long> moduleAdoption = moduleAccessInternalApi.countTenantsByModuleStatus(
                List.of(ModuleAccessStatus.ENABLED, ModuleAccessStatus.TRIAL));
        List<PlatformDashboardSnapshot.RecentPlatformActionSnapshot> recentActions =
                superAdminActionRepository.search(null, null, PageRequest.of(0, 10))
                        .getContent().stream()
                        .map(this::toActionSnapshot)
                        .toList();
        return new PlatformDashboardSnapshot(health, tenants, subscriptions, moduleAdoption, recentActions);
    }

    private PlatformDashboardSnapshot.RecentPlatformActionSnapshot toActionSnapshot(SuperAdminActionJpaEntity entity) {
        return new PlatformDashboardSnapshot.RecentPlatformActionSnapshot(
                entity.getId(),
                entity.getActorUserId(),
                entity.getActionType(),
                entity.getTargetTenantId(),
                entity.getCreatedAt());
    }
}
