package com.yourcompany.erp.platform.plans.application;

import com.yourcompany.erp.common.exception.DomainException;
import com.yourcompany.erp.common.exception.ResourceNotFoundException;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.plans.domain.Plan;
import com.yourcompany.erp.platform.plans.domain.PlanBillingCycle;
import com.yourcompany.erp.platform.plans.domain.PlanStatus;
import com.yourcompany.erp.platform.plans.domain.PlanType;
import com.yourcompany.erp.platform.plans.domain.PlanVersion;
import com.yourcompany.erp.platform.plans.domain.PlanVisibility;
import com.yourcompany.erp.platform.plans.domain.event.PlanCreatedEvent;
import com.yourcompany.erp.platform.plans.domain.event.PlanDeprecatedEvent;
import com.yourcompany.erp.platform.plans.domain.event.PlanEntitlementsChangedEvent;
import com.yourcompany.erp.platform.plans.domain.event.PlanPublishedEvent;
import com.yourcompany.erp.platform.plans.domain.event.PlanVersionCreatedEvent;
import com.yourcompany.erp.platform.plans.infrastructure.messaging.PlanEventPublisher;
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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final PlanPersistence planPersistence;
    private final PlanRepository planRepository;
    private final PlanVersionRepository planVersionRepository;
    private final PlanPriceRepository planPriceRepository;
    private final PlanModuleEntitlementRepository moduleEntitlementRepository;
    private final PlanLimitRepository planLimitRepository;
    private final PlanUpgradePolicyService upgradePolicyService;
    private final PlanAuditRecorder auditRecorder;
    private final PlanEventPublisher eventPublisher;
    private final PlanCacheService planCacheService;

    @Transactional
    public Plan create(String code, String name, String description, PlanType type,
                       PlanVisibility visibility, Integer trialDays, UUID actorId) {
        if (planRepository.findByCode(code).isPresent()) {
            throw DomainException.of("Plan code already exists: " + code);
        }
        Plan plan = Plan.create(UUID.randomUUID(), code, name, type, visibility);
        plan.updateProfile(name, description, visibility, trialDays);
        plan = planPersistence.save(plan);

        PlanVersion version = PlanVersion.create(UUID.randomUUID(), plan.getId(), 1, code, name);
        planPersistence.saveVersion(version);

        auditRecorder.record(plan.getId(), version.getId(), actorId, "PLAN_CREATED", null, code, null);
        eventPublisher.publish(new PlanCreatedEvent(plan.getId(), plan.getCode()), plan.getId());
        return plan;
    }

    @Transactional
    public Plan update(UUID planId, String name, String description, PlanVisibility visibility,
                       Integer trialDays, UUID actorId) {
        Plan plan = planPersistence.requirePlan(planId);
        if (plan.getStatus() == PlanStatus.ARCHIVED) {
            throw DomainException.of("Archived plans cannot be updated");
        }
        plan.updateProfile(name, description, visibility, trialDays);
        plan = planPersistence.save(plan);
        auditRecorder.record(planId, null, actorId, "PLAN_UPDATED", null, name, null);
        planCacheService.invalidatePlan(planId, plan.getCode());
        return plan;
    }

    @Transactional
    public Plan publish(UUID planId, UUID actorId) {
        Plan plan = planPersistence.requirePlan(planId);
        PlanVersionJpaEntity versionEntity = planVersionRepository
                .findByPlanIdAndVersion(planId, plan.getCurrentVersion())
                .orElseThrow(() -> new ResourceNotFoundException("PlanVersion", planId));
        PlanVersion version = planPersistence.requireVersion(versionEntity.getId());
        version.publish(Instant.now());
        plan.publish();
        planPersistence.saveVersion(version);
        plan = planPersistence.save(plan);
        auditRecorder.record(planId, version.getId(), actorId, "PLAN_PUBLISHED", null,
                plan.getStatus().name(), null);
        eventPublisher.publish(new PlanPublishedEvent(planId, version.getId(), plan.getCode()), planId);
        planCacheService.invalidatePlan(planId, plan.getCode());
        return plan;
    }

    @Transactional
    public Plan deprecate(UUID planId, UUID actorId, String reason) {
        Plan plan = planPersistence.requirePlan(planId);
        plan.deprecate();
        plan = planPersistence.save(plan);
        planVersionRepository.findFirstByPlanIdAndStatusOrderByVersionDesc(planId, PlanStatus.ACTIVE.name())
                .ifPresent(v -> {
                    PlanVersion version = planPersistence.requireVersion(v.getId());
                    version.deprecate(Instant.now());
                    planPersistence.saveVersion(version);
                });
        auditRecorder.record(planId, null, actorId, "PLAN_DEPRECATED", plan.getStatus().name(),
                PlanStatus.DEPRECATED.name(), reason);
        eventPublisher.publish(new PlanDeprecatedEvent(planId, plan.getCode()), planId);
        planCacheService.invalidatePlan(planId, plan.getCode());
        return plan;
    }

    @Transactional
    public Plan archive(UUID planId, UUID actorId, String reason) {
        Plan plan = planPersistence.requirePlan(planId);
        plan.archive();
        plan = planPersistence.save(plan);
        auditRecorder.record(planId, null, actorId, "PLAN_ARCHIVED", null, PlanStatus.ARCHIVED.name(), reason);
        planCacheService.invalidatePlan(planId, plan.getCode());
        return plan;
    }

    @Transactional
    public PlanVersion createVersion(UUID planId, UUID actorId) {
        Plan plan = planPersistence.requirePlan(planId);
        int nextVersion = plan.getCurrentVersion() + 1;
        PlanVersion version = PlanVersion.create(UUID.randomUUID(), planId, nextVersion,
                plan.getCode() + "_v" + nextVersion, plan.getName() + " v" + nextVersion);
        plan.incrementVersion();
        planPersistence.save(plan);
        version = planPersistence.saveVersion(version);
        auditRecorder.record(planId, version.getId(), actorId, "PLAN_VERSION_CREATED", null,
                String.valueOf(nextVersion), null);
        eventPublisher.publish(new PlanVersionCreatedEvent(planId, version.getId(), nextVersion), planId);
        return version;
    }

    @Transactional
    public PlanPriceJpaEntity addPrice(UUID planId, int versionNumber, String currency,
                                       PlanBillingCycle billingCycle, BigDecimal amount,
                                       String countryCode, boolean taxInclusive, UUID actorId) {
        PlanVersionJpaEntity version = requireDraftVersion(planId, versionNumber);
        PlanPriceJpaEntity price = new PlanPriceJpaEntity();
        price.setPlanVersionId(version.getId());
        price.setCurrency(currency);
        price.setBillingCycle(billingCycle.name());
        price.setAmount(amount);
        price.setCountryCode(countryCode);
        price.setTaxInclusive(taxInclusive);
        price = planPriceRepository.save(price);
        auditRecorder.record(planId, version.getId(), actorId, "PLAN_PRICE_ADDED", null,
                amount.toPlainString(), null);
        planCacheService.invalidatePlan(planId, null);
        return price;
    }

    @Transactional
    public void configureModules(UUID planId, int versionNumber, List<ModuleCode> modules, UUID actorId) {
        PlanVersionJpaEntity version = requireDraftVersion(planId, versionNumber);
        upgradePolicyService.validateModuleDependencies(modules);
        moduleEntitlementRepository.deleteByPlanVersionId(version.getId());
        for (ModuleCode module : modules) {
            PlanModuleEntitlementJpaEntity e = new PlanModuleEntitlementJpaEntity();
            e.setPlanVersionId(version.getId());
            e.setModuleCode(module.name());
            e.setIncluded(true);
            e.setStatus("INCLUDED");
            moduleEntitlementRepository.save(e);
        }
        auditRecorder.record(planId, version.getId(), actorId, "PLAN_MODULES_CONFIGURED", null,
                modules.toString(), null);
        eventPublisher.publish(new PlanEntitlementsChangedEvent(planId, version.getId()), planId);
        planCacheService.invalidatePlan(planId, null);
    }

    @Transactional
    public void configureLimits(UUID planId, int versionNumber, List<com.yourcompany.erp.platform.plans.api.dto.PlanLimitRequest> limits,
                                UUID actorId) {
        PlanVersionJpaEntity version = requireDraftVersion(planId, versionNumber);
        planLimitRepository.deleteByPlanVersionId(version.getId());
        for (com.yourcompany.erp.platform.plans.api.dto.PlanLimitRequest limit : limits) {
            PlanLimitJpaEntity e = new PlanLimitJpaEntity();
            e.setPlanVersionId(version.getId());
            e.setLimitCode(limit.getLimitCode());
            e.setLimitValue(limit.getLimitValue());
            e.setLimitType(limit.getLimitType());
            e.setEnforcementType(limit.getEnforcementType().name());
            planLimitRepository.save(e);
        }
        auditRecorder.record(planId, version.getId(), actorId, "PLAN_LIMITS_CONFIGURED", null,
                String.valueOf(limits.size()), null);
        eventPublisher.publish(new PlanEntitlementsChangedEvent(planId, version.getId()), planId);
        planCacheService.invalidatePlan(planId, null);
    }

    public List<PlanJpaEntity> listPublicActive() {
        return planRepository.findByIsPublicTrueAndStatus(PlanStatus.ACTIVE.name());
    }

    public PlanJpaEntity requireEntity(UUID planId) {
        return planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Plan", planId));
    }

    private PlanVersionJpaEntity requireDraftVersion(UUID planId, int versionNumber) {
        PlanVersionJpaEntity version = planVersionRepository.findByPlanIdAndVersion(planId, versionNumber)
                .orElseThrow(() -> new ResourceNotFoundException("PlanVersion", planId));
        upgradePolicyService.assertVersionEditable(PlanStatus.valueOf(version.getStatus()));
        return version;
    }
}
