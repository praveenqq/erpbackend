package com.yourcompany.erp.platform.subscriptions.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SubscriptionPaymentRepository extends JpaRepository<SubscriptionPaymentJpaEntity, UUID> {

    List<SubscriptionPaymentJpaEntity> findBySubscriptionIdOrderByCreatedAtDesc(UUID subscriptionId);

    List<SubscriptionPaymentJpaEntity> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
}
