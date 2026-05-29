package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.moduleaccess.domain.AccessMode;
import com.yourcompany.erp.platform.moduleaccess.domain.EntitlementDecision;
import com.yourcompany.erp.platform.moduleaccess.domain.EntitlementDenyReason;
import com.yourcompany.erp.platform.moduleaccess.domain.FeatureCode;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleAccessStatus;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleDefinition;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantFeatureEntitlementJpaEntity;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantFeatureEntitlementRepository;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementJpaEntity;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementRepository;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus;
import com.yourcompany.erp.platform.provisioning.internal.ProvisioningInternalApi;
import com.yourcompany.erp.platform.subscriptions.internal.SubscriptionInternalApi;
import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import com.yourcompany.erp.platform.tenants.internal.TenantInternalApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EntitlementDecisionService {

    private final TenantInternalApi tenantInternalApi;
    private final ProvisioningInternalApi provisioningInternalApi;
    private final SubscriptionInternalApi subscriptionInternalApi;
    private final TenantModuleEntitlementRepository entitlementRepository;
    private final TenantFeatureEntitlementRepository featureEntitlementRepository;
    private final TechnicalModuleRegistry technicalModuleRegistry;
    private final EntitlementCacheService cacheService;
    private final ModuleAccessDenialLogger denialLogger;
    private final EntitlementAuditService auditService;

    @Transactional(readOnly = true)
    public EntitlementDecision evaluate(UUID tenantId, ModuleCode moduleCode, FeatureCode featureCode) {
        return cacheService.getDecision(tenantId, moduleCode, () -> evaluateUncached(tenantId, moduleCode, featureCode));
    }

    @Transactional(readOnly = true)
    public void assertModuleAccess(UUID tenantId, ModuleCode moduleCode, FeatureCode featureCode,
                                   UUID userId, String endpoint) {
        EntitlementDecision decision = evaluate(tenantId, moduleCode, featureCode);
        if (!decision.allowed()) {
            denialLogger.log(tenantId, userId, moduleCode, featureCode, endpoint,
                    decision.reasonCode().name(), decision.subscriptionStatus(),
                    decision.entitlementStatus() != null ? decision.entitlementStatus().name() : null);
            auditService.recordAccessDenied(tenantId, moduleCode, decision.humanMessage());
            throw new BusinessException(decision.reasonCode().name(), decision.humanMessage());
        }
    }

    @Transactional(readOnly = true)
    public boolean isModuleAccessible(UUID tenantId, ModuleCode moduleCode) {
        return evaluate(tenantId, moduleCode, null).allowed();
    }

    private EntitlementDecision evaluateUncached(UUID tenantId, ModuleCode moduleCode, FeatureCode featureCode) {
        if (tenantId == null) {
            return EntitlementDecision.deny(EntitlementDenyReason.NO_TENANT_CONTEXT,
                    "Tenant context is required", null, moduleCode, featureCode,
                    null, null, List.of(), List.of());
        }

        Tenant tenant;
        try {
            tenant = tenantInternalApi.getById(tenantId);
        } catch (Exception ex) {
            return EntitlementDecision.deny(EntitlementDenyReason.TENANT_NOT_ACTIVE,
                    "Tenant not found", tenantId, moduleCode, featureCode,
                    null, null, List.of(), List.of());
        }

        if (tenant.getStatus() == TenantStatus.SUSPENDED || tenant.getStatus() == TenantStatus.CANCELLED) {
            return EntitlementDecision.deny(EntitlementDenyReason.TENANT_SUSPENDED,
                    "Tenant is suspended or cancelled", tenantId, moduleCode, featureCode,
                    null, null, List.of(), List.of());
        }
        if (tenant.getStatus() != TenantStatus.ACTIVE) {
            return EntitlementDecision.deny(EntitlementDenyReason.TENANT_NOT_ACTIVE,
                    "Tenant is not active", tenantId, moduleCode, featureCode,
                    null, null, List.of(), List.of());
        }

        Optional<Subscription> subscriptionOpt = subscriptionInternalApi.findCurrentByTenantId(tenantId);
        String subscriptionStatus = subscriptionOpt.map(s -> s.getStatus().name()).orElse(null);

        if (subscriptionOpt.isEmpty()) {
            return EntitlementDecision.deny(EntitlementDenyReason.SUBSCRIPTION_INACTIVE,
                    "No active subscription", tenantId, moduleCode, featureCode,
                    subscriptionStatus, null, List.of(), List.of());
        }

        Subscription subscription = subscriptionOpt.get();
        if (!subscription.allowsAccess()) {
            EntitlementDenyReason reason = subscription.getStatus() == SubscriptionStatus.PAST_DUE
                    || subscription.getStatus() == SubscriptionStatus.GRACE_PERIOD
                    ? EntitlementDenyReason.PAYMENT_FAILED
                    : EntitlementDenyReason.SUBSCRIPTION_EXPIRED;
            return EntitlementDecision.deny(reason,
                    "Subscription does not allow access", tenantId, moduleCode, featureCode,
                    subscriptionStatus, null, List.of(), List.of());
        }

        Optional<TenantModuleEntitlementJpaEntity> entitlementOpt =
                entitlementRepository.findByTenantIdAndModuleCode(tenantId, moduleCode);

        if (entitlementOpt.isEmpty()) {
            return EntitlementDecision.deny(EntitlementDenyReason.MODULE_NOT_ENABLED,
                    "Module %s is not enabled".formatted(moduleCode), tenantId, moduleCode, featureCode,
                    subscriptionStatus, ModuleAccessStatus.DISABLED, List.of(), List.of());
        }

        TenantModuleEntitlementJpaEntity entitlement = entitlementOpt.get();
        Instant now = Instant.now();
        ModuleAccessStatus status = resolveEffectiveStatus(entitlement, now);

        if (status == ModuleAccessStatus.EXPIRED) {
            return EntitlementDecision.deny(EntitlementDenyReason.MODULE_TRIAL_EXPIRED,
                    "Module trial or entitlement has expired", tenantId, moduleCode, featureCode,
                    subscriptionStatus, status, List.of(), List.of());
        }
        if (status == ModuleAccessStatus.SUSPENDED) {
            return EntitlementDecision.deny(EntitlementDenyReason.MODULE_SUSPENDED,
                    "Module is suspended", tenantId, moduleCode, featureCode,
                    subscriptionStatus, status, List.of(), List.of());
        }
        if (status == ModuleAccessStatus.PENDING_ACTIVATION || status == ModuleAccessStatus.PENDING_DEACTIVATION) {
            return EntitlementDecision.deny(EntitlementDenyReason.MODULE_PENDING,
                    "Module activation is pending", tenantId, moduleCode, featureCode,
                    subscriptionStatus, status, List.of(), List.of());
        }
        if (!status.grantsAccessAt(now, entitlement.getEndsAt(), entitlement.getGraceUntil())) {
            return EntitlementDecision.deny(EntitlementDenyReason.MODULE_TRIAL_EXPIRED,
                    "Module access period has ended", tenantId, moduleCode, featureCode,
                    subscriptionStatus, status, List.of(), List.of());
        }
        if (entitlement.getAccessMode() == AccessMode.NO_ACCESS) {
            return EntitlementDecision.deny(EntitlementDenyReason.ACCESS_MODE_BLOCKED,
                    "Module access mode is NO_ACCESS", tenantId, moduleCode, featureCode,
                    subscriptionStatus, status, List.of(), List.of());
        }

        List<ModuleCode> missingDeps = findMissingDependencies(tenantId, moduleCode, now);
        if (!missingDeps.isEmpty()) {
            return EntitlementDecision.deny(EntitlementDenyReason.MODULE_DEPENDENCY_MISSING,
                    "Missing dependencies: " + missingDeps, tenantId, moduleCode, featureCode,
                    subscriptionStatus, status, missingDeps, List.of());
        }

        if (featureCode != null) {
            if (!isFeatureEnabled(tenantId, moduleCode, featureCode, now)) {
                return EntitlementDecision.deny(EntitlementDenyReason.FEATURE_NOT_ENABLED,
                        "Feature %s is not enabled".formatted(featureCode), tenantId, moduleCode, featureCode,
                        subscriptionStatus, status, List.of(), List.of());
            }
        }

        if (provisioningInternalApi.requiresSetupForModule(moduleCode)
                && !provisioningInternalApi.isMinimumSetupComplete(tenantId)) {
            return EntitlementDecision.deny(EntitlementDenyReason.SETUP_INCOMPLETE,
                    "Complete company setup before accessing this module", tenantId, moduleCode, featureCode,
                    subscriptionStatus, status, List.of(), List.of());
        }

        return EntitlementDecision.allow(tenantId, moduleCode, status, entitlement.getAccessMode(), subscriptionStatus);
    }

    private ModuleAccessStatus resolveEffectiveStatus(TenantModuleEntitlementJpaEntity entitlement, Instant now) {
        ModuleAccessStatus status = entitlement.getStatus();
        if (status == ModuleAccessStatus.TRIAL && entitlement.getEndsAt() != null && now.isAfter(entitlement.getEndsAt())) {
            if (entitlement.getGraceUntil() != null && now.isBefore(entitlement.getGraceUntil())) {
                return ModuleAccessStatus.GRACE_PERIOD;
            }
            return ModuleAccessStatus.EXPIRED;
        }
        return status;
    }

    private List<ModuleCode> findMissingDependencies(UUID tenantId, ModuleCode moduleCode, Instant now) {
        ModuleDefinition definition = technicalModuleRegistry.find(moduleCode).orElse(null);
        if (definition == null) {
            return List.of();
        }
        List<ModuleCode> missing = new ArrayList<>();
        for (ModuleCode dep : definition.dependsOnModules()) {
            if (!isDependencyMet(tenantId, dep, now)) {
                missing.add(dep);
            }
        }
        return missing;
    }

    private boolean isDependencyMet(UUID tenantId, ModuleCode dep, Instant now) {
        return entitlementRepository.findByTenantIdAndModuleCode(tenantId, dep)
                .map(e -> {
                    ModuleAccessStatus status = resolveEffectiveStatus(e, now);
                    return status.grantsAccessAt(now, e.getEndsAt(), e.getGraceUntil());
                })
                .orElse(false);
    }

    private boolean isFeatureEnabled(UUID tenantId, ModuleCode moduleCode, FeatureCode featureCode, Instant now) {
        return featureEntitlementRepository
                .findByTenantIdAndModuleCodeAndFeatureCode(tenantId, moduleCode.name(), featureCode.name())
                .map(f -> "ENABLED".equals(f.getStatus())
                        && (f.getEndsAt() == null || now.isBefore(f.getEndsAt())))
                .orElse(true);
    }

    public void invalidateCache(UUID tenantId) {
        cacheService.invalidateTenant(tenantId);
    }
}
