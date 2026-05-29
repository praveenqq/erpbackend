package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleAccessStatus;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.internal.ModuleAccessInternalApi;
import com.yourcompany.erp.platform.plans.application.PlanEntitlementResolver;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.internal.SubscriptionInternalApi;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionAddonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EntitlementMismatchDetector {

    private final SubscriptionInternalApi subscriptionInternalApi;
    private final PlanEntitlementResolver planEntitlementResolver;
    private final SubscriptionAddonRepository addonRepository;
    private final ModuleAccessInternalApi moduleAccessInternalApi;
    private final SubscriptionEntitlementSyncService entitlementSyncService;

    @Transactional(readOnly = true)
    public List<UUID> findTenantsWithMismatch() {
        List<UUID> mismatched = new ArrayList<>();
        for (Subscription sub : subscriptionInternalApi.findAllCurrent()) {
            if (detectMismatch(sub)) {
                mismatched.add(sub.getTenantId());
            }
        }
        return mismatched;
    }

    @Transactional(readOnly = true)
    public boolean hasMismatch(UUID tenantId) {
        return subscriptionInternalApi.findCurrentByTenantId(tenantId)
                .map(this::detectMismatch)
                .orElse(false);
    }

    @Transactional
    public void repair(UUID tenantId) {
        subscriptionInternalApi.findCurrentByTenantId(tenantId)
                .ifPresent(entitlementSyncService::syncFromSubscription);
    }

    @Transactional
    public int repairAll() {
        int repaired = 0;
        for (UUID tenantId : findTenantsWithMismatch()) {
            repair(tenantId);
            repaired++;
        }
        return repaired;
    }

    private boolean detectMismatch(Subscription subscription) {
        Set<ModuleCode> expected = new HashSet<>(planEntitlementResolver.resolve(subscription.getPlanId()).modules());
        addonRepository.findBySubscriptionIdAndStatus(subscription.getId(), "ACTIVE").forEach(addon -> {
            if (addon.getModuleCode() != null) {
                try {
                    expected.add(ModuleCode.valueOf(addon.getModuleCode()));
                } catch (IllegalArgumentException ignored) {
                }
            }
        });
        ModuleAccessStatus expectedStatus = !subscription.allowsAccess()
                ? ModuleAccessStatus.DISABLED
                : subscription.getStatus() == com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus.TRIALING
                ? ModuleAccessStatus.TRIAL : ModuleAccessStatus.ENABLED;
        for (ModuleCode code : expected) {
            var status = moduleAccessInternalApi.findModuleStatus(subscription.getTenantId(), code);
            if (status.isEmpty() || status.get() != expectedStatus) {
                return true;
            }
        }
        return false;
    }
}
