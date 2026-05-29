package com.yourcompany.erp.platform.plans.internal;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourcompany.erp.common.exception.DomainException;
import com.yourcompany.erp.common.exception.ResourceNotFoundException;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.plans.application.PlanCacheService;
import com.yourcompany.erp.platform.plans.application.PlanSnapshot;
import com.yourcompany.erp.platform.plans.application.PlanUpgradePolicyService;
import com.yourcompany.erp.platform.plans.domain.Plan;
import com.yourcompany.erp.platform.plans.domain.PlanBillingCycle;
import com.yourcompany.erp.platform.plans.domain.PlanStatus;
import com.yourcompany.erp.platform.plans.domain.PlanVersion;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanJpaEntity;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanLimitJpaEntity;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanLimitRepository;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanModuleEntitlementJpaEntity;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanModuleEntitlementRepository;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanPersistence;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanPriceJpaEntity;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanPriceRepository;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanRepository;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanVersionJpaEntity;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanVersionRepository;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanFeatureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PlanInternalApi {

    private final PlanRepository planRepository;
    private final PlanVersionRepository planVersionRepository;
    private final PlanPriceRepository planPriceRepository;
    private final PlanModuleEntitlementRepository moduleEntitlementRepository;
    private final PlanLimitRepository planLimitRepository;
    private final PlanFeatureRepository planFeatureRepository;
    private final PlanPersistence planPersistence;
    private final PlanUpgradePolicyService upgradePolicyService;
    private final PlanCacheService planCacheService;
    private final ObjectMapper objectMapper;

    public PlanSnapshot resolve(UUID planId) {
        return resolve(planId, null, PlanBillingCycle.MONTHLY.name(), null);
    }

    public PlanSnapshot resolve(UUID planId, UUID planVersionId, String billingCycle, String countryCode) {
        PlanJpaEntity plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Plan", planId));
        if (PlanStatus.valueOf(plan.getStatus()) != PlanStatus.ACTIVE && planVersionId == null) {
            throw DomainException.of("Plan %s does not accept new subscriptions".formatted(plan.getCode()));
        }
        PlanVersionJpaEntity version = resolveVersionEntity(plan, planVersionId);
        PlanSnapshot cached = planCacheService.getByVersionId(version.getId());
        if (cached != null) {
            return cached;
        }
        PlanSnapshot snapshot = buildSnapshot(plan, version, billingCycle, countryCode);
        planCacheService.put(snapshot);
        return snapshot;
    }

    public PlanSnapshot resolveByVersionId(UUID planVersionId) {
        PlanVersionJpaEntity version = planVersionRepository.findById(planVersionId)
                .orElseThrow(() -> new ResourceNotFoundException("PlanVersion", planVersionId));
        PlanJpaEntity plan = planRepository.findById(version.getPlanId())
                .orElseThrow(() -> new ResourceNotFoundException("Plan", version.getPlanId()));
        return buildSnapshot(plan, version, version.getBillingCycle(), null);
    }

    public PlanSnapshot getActivePlanVersion(String planCode) {
        PlanSnapshot cached = planCacheService.getActiveByCode(planCode);
        if (cached != null) {
            return cached;
        }
        PlanJpaEntity plan = planRepository.findByCode(planCode)
                .orElseThrow(() -> new ResourceNotFoundException("Plan", planCode));
        PlanVersionJpaEntity version = planVersionRepository
                .findFirstByPlanIdAndStatusOrderByVersionDesc(plan.getId(), PlanStatus.ACTIVE.name())
                .orElseGet(() -> ensureLegacyVersion(plan));
        PlanSnapshot snapshot = buildSnapshot(plan, version, version.getBillingCycle(), null);
        planCacheService.put(snapshot);
        return snapshot;
    }

    public List<ModuleCode> getPlanEntitlements(UUID planVersionId) {
        return resolveByVersionId(planVersionId).modules();
    }

    public Map<String, Long> getPlanLimits(UUID planVersionId) {
        return resolveByVersionId(planVersionId).limits();
    }

    public void validateUpgradePath(UUID currentPlanId, UUID targetPlanId) {
        upgradePolicyService.assertUpgradeAllowed(currentPlanId, targetPlanId);
        Plan target = planPersistence.requirePlan(targetPlanId);
        if (!target.acceptsNewSubscriptions()) {
            throw DomainException.of("Target plan is not active");
        }
    }

    public void validatePlanForSubscription(UUID planId, UUID planVersionId) {
        Plan plan = planPersistence.requirePlan(planId);
        if (!plan.acceptsNewSubscriptions()) {
            throw DomainException.of("Deprecated or archived plans cannot be subscribed");
        }
        PlanVersion version = planPersistence.requireVersion(planVersionId);
        if (!version.getPlanId().equals(planId)) {
            throw DomainException.of("Plan version does not belong to plan");
        }
        if (!version.acceptsNewSubscriptions()) {
            throw DomainException.of("Plan version is not available for new subscriptions");
        }
    }

    private PlanVersionJpaEntity resolveVersionEntity(PlanJpaEntity plan, UUID planVersionId) {
        if (planVersionId != null) {
            PlanVersionJpaEntity version = planVersionRepository.findById(planVersionId)
                    .orElseThrow(() -> new ResourceNotFoundException("PlanVersion", planVersionId));
            if (!version.getPlanId().equals(plan.getId())) {
                throw DomainException.of("Plan version does not belong to plan");
            }
            return version;
        }
        return planVersionRepository
                .findFirstByPlanIdAndStatusOrderByVersionDesc(plan.getId(), PlanStatus.ACTIVE.name())
                .orElseGet(() -> ensureLegacyVersion(plan));
    }

    private PlanVersionJpaEntity ensureLegacyVersion(PlanJpaEntity plan) {
        return planVersionRepository.findByPlanIdAndVersion(plan.getId(), plan.getCurrentVersion())
                .orElseGet(() -> {
                    PlanVersionJpaEntity v = new PlanVersionJpaEntity();
                    v.setPlanId(plan.getId());
                    v.setVersion(plan.getCurrentVersion());
                    v.setCode(plan.getCode());
                    v.setName(plan.getName());
                    v.setBillingCycle(plan.getBillingCycle() != null ? plan.getBillingCycle() : "MONTHLY");
                    v.setPriceAmount(plan.getPriceAmount() != null ? plan.getPriceAmount() : BigDecimal.ZERO);
                    v.setCurrency(plan.getCurrency() != null ? plan.getCurrency() : "USD");
                    v.setStatus(PlanStatus.ACTIVE.name());
                    v.setActive(true);
                    return planVersionRepository.save(v);
                });
    }

    private PlanSnapshot buildSnapshot(PlanJpaEntity plan, PlanVersionJpaEntity version,
                                       String billingCycle, String countryCode) {
        String cycle = billingCycle != null ? billingCycle : version.getBillingCycle();
        BigDecimal price = resolvePrice(version.getId(), cycle, countryCode, version);
        List<ModuleCode> modules = resolveModules(plan.getId(), version);
        Map<String, Long> limits = resolveLimits(version);
        return new PlanSnapshot(
                plan.getId(),
                version.getId(),
                plan.getCode(),
                plan.getName(),
                version.getVersion(),
                price,
                version.getCurrency() != null ? version.getCurrency() : plan.getCurrency(),
                cycle,
                modules,
                limits
        );
    }

    private BigDecimal resolvePrice(UUID planVersionId, String billingCycle, String countryCode,
                                    PlanVersionJpaEntity versionFallback) {
        List<PlanPriceJpaEntity> prices = planPriceRepository.findByPlanVersionId(planVersionId);
        if (!prices.isEmpty()) {
            return prices.stream()
                    .filter(p -> billingCycle.equalsIgnoreCase(p.getBillingCycle()))
                    .filter(p -> countryCode == null || countryCode.equals(p.getCountryCode())
                            || p.getCountryCode() == null)
                    .findFirst()
                    .map(PlanPriceJpaEntity::getAmount)
                    .orElseGet(() -> prices.get(0).getAmount());
        }
        return versionFallback.getPriceAmount() != null ? versionFallback.getPriceAmount() : BigDecimal.ZERO;
    }

    private List<ModuleCode> resolveModules(UUID planId, PlanVersionJpaEntity version) {
        List<PlanModuleEntitlementJpaEntity> entitlements =
                moduleEntitlementRepository.findByPlanVersionIdAndIsIncludedTrue(version.getId());
        if (!entitlements.isEmpty()) {
            return entitlements.stream()
                    .map(e -> parseModule(e.getModuleCode()))
                    .filter(m -> m != null)
                    .distinct()
                    .toList();
        }
        List<ModuleCode> fromJson = parseModulesJson(version.getIncludedModulesJson());
        if (!fromJson.isEmpty()) {
            return fromJson;
        }
        return planFeatureRepository.findByPlanIdAndEnabledTrue(planId).stream()
                .map(f -> parseModule(f.getFeatureCode()))
                .filter(m -> m != null)
                .distinct()
                .toList();
    }

    private Map<String, Long> resolveLimits(PlanVersionJpaEntity version) {
        List<PlanLimitJpaEntity> limits = planLimitRepository.findByPlanVersionId(version.getId());
        if (!limits.isEmpty()) {
            Map<String, Long> map = new HashMap<>();
            limits.forEach(l -> map.put(l.getLimitCode(), l.getLimitValue()));
            return map;
        }
        Map<String, Long> fromJson = parseLimitsJson(version.getLimitsJson());
        if (!fromJson.isEmpty()) {
            return fromJson;
        }
        return defaultLimits();
    }

    private List<ModuleCode> parseModulesJson(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            List<String> codes = objectMapper.readValue(json, new TypeReference<>() {});
            List<ModuleCode> modules = new ArrayList<>();
            for (String code : codes) {
                ModuleCode m = parseModule(code);
                if (m != null) {
                    modules.add(m);
                }
            }
            return modules;
        } catch (Exception ex) {
            return List.of();
        }
    }

    private Map<String, Long> parseLimitsJson(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception ex) {
            return Map.of();
        }
    }

    private ModuleCode parseModule(String code) {
        try {
            return ModuleCode.valueOf(code);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private Map<String, Long> defaultLimits() {
        Map<String, Long> limits = new HashMap<>();
        limits.put("MAX_USERS", 50L);
        limits.put("MAX_EMPLOYEES", 100L);
        limits.put("MAX_COMPANIES", 1L);
        limits.put("MAX_BRANCHES", 5L);
        limits.put("MAX_STORAGE_MB", 1024L);
        limits.put("MAX_EXPENSE_CLAIMS_MONTHLY", 2000L);
        limits.put("MAX_PAYROLL_RUNS_MONTHLY", 1L);
        return limits;
    }

    public UUID findPlanIdByCode(String planCode) {
        return planRepository.findByCode(planCode)
                .map(PlanJpaEntity::getId)
                .orElse(null);
    }

    public String findPlanCodeById(UUID planId) {
        return planRepository.findById(planId)
                .map(PlanJpaEntity::getCode)
                .orElse(null);
    }

    public UUID resolveProvisioningPlanId(String planCode) {
        String code = planCode != null && !planCode.isBlank() ? planCode : "STANDARD";
        return planRepository.findByCode(code)
                .or(() -> planRepository.findByCode("STANDARD"))
                .or(() -> planRepository.findAll().stream().findFirst())
                .map(PlanJpaEntity::getId)
                .orElseThrow(() -> new IllegalStateException("No plans configured"));
    }

    public boolean isUpgradeByPrice(UUID oldPlanId, UUID newPlanId) {
        PlanJpaEntity oldPlan = planRepository.findById(oldPlanId).orElse(null);
        PlanJpaEntity newPlan = planRepository.findById(newPlanId).orElse(null);
        if (oldPlan == null || newPlan == null
                || oldPlan.getPriceAmount() == null || newPlan.getPriceAmount() == null) {
            return true;
        }
        return newPlan.getPriceAmount().compareTo(oldPlan.getPriceAmount()) >= 0;
    }

    public List<PublicPlanSummary> listPublicPlanSummaries() {
        return planRepository.findByIsPublicTrueAndStatus(PlanStatus.ACTIVE.name()).stream()
                .map(plan -> new PublicPlanSummary(plan.getId(), plan.getCode(), plan.getName()))
                .toList();
    }

    public record PublicPlanSummary(UUID planId, String planCode, String planName) {
    }
}
