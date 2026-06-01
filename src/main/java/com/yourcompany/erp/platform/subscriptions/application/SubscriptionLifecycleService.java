package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.platform.subscriptions.application.usecase.*;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionAddonJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionLifecycleService {

    private final StartTrialUseCase startTrialUseCase;
    private final CreateSubscriptionUseCase createSubscriptionUseCase;
    private final ActivateSubscriptionUseCase activateSubscriptionUseCase;
    private final RenewSubscriptionUseCase renewSubscriptionUseCase;
    private final CancelSubscriptionUseCase cancelSubscriptionUseCase;
    private final SuspendSubscriptionUseCase suspendSubscriptionUseCase;
    private final ResumeSubscriptionUseCase resumeSubscriptionUseCase;
    private final ChangePlanUseCase changePlanUseCase;
    private final AddSubscriptionAddonUseCase addSubscriptionAddonUseCase;
    private final RemoveSubscriptionAddonUseCase removeSubscriptionAddonUseCase;
    private final ManualEntitlementRecalculateUseCase manualEntitlementRecalculateUseCase;
    private final SubscriptionPersistence subscriptionPersistence;
    private final SubscriptionAddonService addonService;

    @Transactional
    public Subscription startTrial(UUID tenantId, UUID planId, int trialDays, UUID actorId) {
        return startTrialUseCase.execute(tenantId, planId, trialDays, actorId);
    }

    @Transactional
    public Subscription create(UUID tenantId, UUID planId, UUID actorId) {
        return createSubscriptionUseCase.execute(tenantId, planId, actorId);
    }

    @Transactional
    public Subscription activate(UUID subscriptionId, UUID actorId) {
        return activateSubscriptionUseCase.execute(subscriptionId, actorId);
    }

    @Transactional
    public Subscription renew(UUID subscriptionId, UUID actorId) {
        return renewSubscriptionUseCase.execute(subscriptionId, actorId);
    }

    @Transactional
    public Subscription cancel(UUID subscriptionId, String reason, boolean immediate, UUID actorId) {
        return cancelSubscriptionUseCase.execute(subscriptionId, reason, immediate, actorId);
    }

    @Transactional
    public Subscription suspend(UUID subscriptionId, String reason, UUID actorId) {
        return suspendSubscriptionUseCase.execute(subscriptionId, reason, actorId);
    }

    @Transactional
    public Subscription resume(UUID subscriptionId, UUID actorId) {
        return resumeSubscriptionUseCase.execute(subscriptionId, actorId);
    }

    @Transactional
    public Subscription changePlan(UUID subscriptionId, UUID newPlanId, UUID actorId, String reason) {
        return changePlanUseCase.execute(subscriptionId, newPlanId, actorId, reason);
    }

    @Transactional
    public SubscriptionAddonJpaEntity addAddon(UUID subscriptionId, String addonCode, String name,
                                               String moduleCode, int quantity, UUID actorId) {
        return addSubscriptionAddonUseCase.execute(subscriptionId, addonCode, name, moduleCode, quantity, actorId);
    }

    @Transactional
    public void removeAddon(UUID subscriptionId, UUID addonId, UUID actorId) {
        removeSubscriptionAddonUseCase.execute(subscriptionId, addonId, actorId);
    }

    @Transactional
    public void recalculateEntitlements(UUID subscriptionId, UUID actorId) {
        manualEntitlementRecalculateUseCase.execute(subscriptionId, actorId);
    }

    @Transactional(readOnly = true)
    public List<SubscriptionAddonJpaEntity> listAddons(UUID subscriptionId) {
        return addonService.listActive(subscriptionId);
    }

    @Transactional(readOnly = true)
    public Subscription getById(UUID id) {
        return subscriptionPersistence.getById(id);
    }
}
