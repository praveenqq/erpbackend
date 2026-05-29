package com.yourcompany.erp.platform.subscriptions.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SubscriptionEntitlementHistoryRepository
        extends JpaRepository<SubscriptionEntitlementHistoryJpaEntity, UUID> {
}
