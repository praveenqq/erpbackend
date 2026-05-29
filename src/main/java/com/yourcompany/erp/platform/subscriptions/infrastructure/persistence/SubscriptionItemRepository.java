package com.yourcompany.erp.platform.subscriptions.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SubscriptionItemRepository extends JpaRepository<SubscriptionItemJpaEntity, UUID> {

    List<SubscriptionItemJpaEntity> findBySubscriptionIdAndStatus(UUID subscriptionId, String status);
}
