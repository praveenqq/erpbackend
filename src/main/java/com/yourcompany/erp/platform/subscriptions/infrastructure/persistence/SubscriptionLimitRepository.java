package com.yourcompany.erp.platform.subscriptions.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionLimitRepository extends JpaRepository<SubscriptionLimitJpaEntity, UUID> {

    List<SubscriptionLimitJpaEntity> findBySubscriptionId(UUID subscriptionId);

    Optional<SubscriptionLimitJpaEntity> findBySubscriptionIdAndLimitCode(UUID subscriptionId, String limitCode);
}
