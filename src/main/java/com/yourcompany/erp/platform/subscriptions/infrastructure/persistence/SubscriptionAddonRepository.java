package com.yourcompany.erp.platform.subscriptions.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionAddonRepository extends JpaRepository<SubscriptionAddonJpaEntity, UUID> {

    List<SubscriptionAddonJpaEntity> findBySubscriptionIdAndStatus(UUID subscriptionId, String status);

    Optional<SubscriptionAddonJpaEntity> findBySubscriptionIdAndAddonCode(UUID subscriptionId, String addonCode);
}
