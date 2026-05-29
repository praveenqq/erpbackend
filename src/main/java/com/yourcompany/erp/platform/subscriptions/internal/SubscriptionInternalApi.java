package com.yourcompany.erp.platform.subscriptions.internal;

import com.yourcompany.erp.platform.subscriptions.application.SubscriptionUsageEnforcement;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionMapper;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.PaymentWebhookEventRepository;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SubscriptionInternalApi {

    private final SubscriptionPersistence subscriptionPersistence;
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionMapper subscriptionMapper;
    private final PaymentWebhookEventRepository webhookEventRepository;
    private final SubscriptionUsageEnforcement usageEnforcement;

    public Optional<Subscription> findCurrentByTenantId(UUID tenantId) {
        return subscriptionPersistence.findCurrentByTenantId(tenantId);
    }

    public Subscription getCurrentByTenantId(UUID tenantId) {
        return subscriptionPersistence.getCurrentByTenantId(tenantId);
    }

    public boolean hasCurrentSubscription(UUID tenantId) {
        return subscriptionRepository.findCurrentByTenantId(tenantId).isPresent();
    }

    public long countByStatus(SubscriptionStatus status) {
        return subscriptionRepository.countByStatus(status);
    }

    public List<Subscription> findAllCurrent() {
        return subscriptionRepository.findAll().stream()
                .filter(SubscriptionJpaEntity::isCurrent)
                .map(subscriptionMapper::toDomain)
                .toList();
    }

    public long countFailedWebhooks() {
        return webhookEventRepository.countByStatus("FAILED");
    }

    public Subscription extendTrial(UUID subscriptionId, int extraDays) {
        Subscription sub = subscriptionPersistence.getByIdForUpdate(subscriptionId);
        sub.extendTrial(extraDays);
        return subscriptionPersistence.save(sub);
    }

    public void beforeExpenseCreated(UUID tenantId) {
        usageEnforcement.beforeExpenseCreated(tenantId);
    }

    public void afterExpenseCreated(UUID tenantId) {
        usageEnforcement.afterExpenseCreated(tenantId);
    }

    public void beforeUserCreated(UUID tenantId) {
        usageEnforcement.beforeUserCreated(tenantId);
    }

    public void afterUserCreated(UUID tenantId) {
        usageEnforcement.afterUserCreated(tenantId);
    }

    public void beforeCompanyCreated(UUID tenantId) {
        usageEnforcement.beforeCompanyCreated(tenantId);
    }

    public void afterCompanyCreated(UUID tenantId) {
        usageEnforcement.afterCompanyCreated(tenantId);
    }

    public void beforeEmployeeCreated(UUID tenantId) {
        usageEnforcement.beforeEmployeeCreated(tenantId);
    }

    public void afterEmployeeCreated(UUID tenantId) {
        usageEnforcement.afterEmployeeCreated(tenantId);
    }

    public void beforeBranchCreated(UUID tenantId) {
        usageEnforcement.beforeBranchCreated(tenantId);
    }

    public void afterBranchCreated(UUID tenantId) {
        usageEnforcement.afterBranchCreated(tenantId);
    }
}
