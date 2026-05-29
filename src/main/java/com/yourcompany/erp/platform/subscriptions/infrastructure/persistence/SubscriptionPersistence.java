package com.yourcompany.erp.platform.subscriptions.infrastructure.persistence;

import com.yourcompany.erp.common.exception.ResourceNotFoundException;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SubscriptionPersistence {

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionMapper subscriptionMapper;

    public Subscription save(Subscription subscription) {
        SubscriptionJpaEntity entity = subscriptionRepository.findById(subscription.getId())
                .orElseGet(() -> subscriptionMapper.toNewEntity(subscription));
        subscriptionMapper.applyToEntity(subscription, entity);
        return subscriptionMapper.toDomain(subscriptionRepository.save(entity));
    }

    public Subscription getById(UUID id) {
        return subscriptionRepository.findById(id)
                .map(subscriptionMapper::toDomain)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", id));
    }

    public Subscription getByIdForUpdate(UUID id) {
        return subscriptionRepository.findByIdForUpdate(id)
                .map(subscriptionMapper::toDomain)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", id));
    }

    public Optional<Subscription> findCurrentByTenantId(UUID tenantId) {
        return subscriptionRepository.findCurrentByTenantId(tenantId).map(subscriptionMapper::toDomain);
    }

    public Optional<Subscription> findByProviderSubscriptionId(String providerSubscriptionId) {
        return subscriptionRepository.findByProviderSubscriptionId(providerSubscriptionId)
                .map(subscriptionMapper::toDomain);
    }

    public Subscription getCurrentByTenantId(UUID tenantId) {
        return findCurrentByTenantId(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription for tenant", tenantId));
    }
}
