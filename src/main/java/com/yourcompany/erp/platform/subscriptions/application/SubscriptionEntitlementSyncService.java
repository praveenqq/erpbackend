package com.yourcompany.erp.platform.subscriptions.application;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourcompany.erp.platform.moduleaccess.application.EntitlementCacheService;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleAccessStatus;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.internal.ModuleAccessInternalApi;
import com.yourcompany.erp.platform.plans.application.PlanEntitlementResolver;
import com.yourcompany.erp.platform.plans.application.PlanSnapshot;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus;
import com.yourcompany.erp.platform.subscriptions.domain.event.SubscriptionLifecycleEvent;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionAddonJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionAddonRepository;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionEntitlementHistoryJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionEntitlementHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionEntitlementSyncService {

    private final ModuleAccessInternalApi moduleAccessInternalApi;
    private final PlanEntitlementResolver planEntitlementResolver;
    private final SubscriptionAddonRepository addonRepository;
    private final SubscriptionEntitlementHistoryRepository entitlementHistoryRepository;
    private final SubscriptionLifecycleNotifier lifecycleNotifier;
    private final EntitlementCacheService entitlementCacheService;
    private final ObjectMapper objectMapper;

    @Transactional
    public void syncFromSubscription(Subscription subscription) {
        List<ModuleCode> modules = parseModules(subscription.getIncludedModulesSnapshotJson());
        if (modules.isEmpty()) {
            PlanSnapshot snapshot = planEntitlementResolver.resolve(subscription.getPlanId());
            modules = snapshot.modules();
        }
        Set<ModuleCode> allowed = new HashSet<>(modules);
        addonRepository.findBySubscriptionIdAndStatus(subscription.getId(), "ACTIVE").stream()
                .map(SubscriptionAddonJpaEntity::getModuleCode)
                .filter(code -> code != null && !code.isBlank())
                .forEach(code -> {
                    try {
                        allowed.add(ModuleCode.valueOf(code));
                    } catch (IllegalArgumentException ignored) {
                    }
                });

        ModuleAccessStatus accessStatus = subscription.getStatus() == SubscriptionStatus.TRIALING
                ? ModuleAccessStatus.TRIAL : ModuleAccessStatus.ENABLED;
        if (!subscription.allowsAccess()) {
            accessStatus = ModuleAccessStatus.DISABLED;
        }

        moduleAccessInternalApi.listModuleCodes(subscription.getTenantId()).forEach(moduleCode -> {
            if (!allowed.contains(moduleCode)) {
                recordHistory(subscription, moduleCode.name(),
                        moduleAccessInternalApi.findModuleStatus(subscription.getTenantId(), moduleCode)
                                .map(Enum::name).orElse(null),
                        ModuleAccessStatus.DISABLED.name(), "Plan sync");
            }
        });
        moduleAccessInternalApi.syncPlanEntitlements(
                subscription.getTenantId(),
                subscription.getId(),
                allowed,
                accessStatus,
                subscription.getTrialEnd());
        lifecycleNotifier.notifyLifecycle(subscription.getId(), subscription.getTenantId(),
                "ENTITLEMENTS_RECALCULATED", null, null, null, null,
                SubscriptionLifecycleEvent.entitlementsChanged(subscription.getId(), subscription.getTenantId()));
        log.info("Synced {} module entitlements for tenant {}", allowed.size(), subscription.getTenantId());
        entitlementCacheService.invalidateTenant(subscription.getTenantId());
    }

    private void recordHistory(Subscription subscription, String moduleCode, String oldStatus,
                               String newStatus, String reason) {
        SubscriptionEntitlementHistoryJpaEntity history = new SubscriptionEntitlementHistoryJpaEntity();
        history.setSubscriptionId(subscription.getId());
        history.setTenantId(subscription.getTenantId());
        history.setModuleCode(moduleCode);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setReason(reason);
        entitlementHistoryRepository.save(history);
    }

    private List<ModuleCode> parseModules(String json) {
        try {
            List<String> names = objectMapper.readValue(json, new TypeReference<>() { });
            return names.stream()
                    .map(n -> {
                        try {
                            return ModuleCode.valueOf(n);
                        } catch (IllegalArgumentException ex) {
                            return null;
                        }
                    })
                    .filter(m -> m != null)
                    .toList();
        } catch (Exception ex) {
            return List.of();
        }
    }
}
