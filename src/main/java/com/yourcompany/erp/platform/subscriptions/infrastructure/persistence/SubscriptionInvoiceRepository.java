package com.yourcompany.erp.platform.subscriptions.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SubscriptionInvoiceRepository extends JpaRepository<SubscriptionInvoiceJpaEntity, UUID> {

    List<SubscriptionInvoiceJpaEntity> findBySubscriptionIdOrderByCreatedAtDesc(UUID subscriptionId);

    List<SubscriptionInvoiceJpaEntity> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
}
