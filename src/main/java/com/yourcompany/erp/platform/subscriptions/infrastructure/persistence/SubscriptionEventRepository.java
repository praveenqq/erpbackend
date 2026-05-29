package com.yourcompany.erp.platform.subscriptions.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SubscriptionEventRepository extends JpaRepository<SubscriptionEventJpaEntity, UUID> {

    Page<SubscriptionEventJpaEntity> findBySubscriptionIdOrderByCreatedAtDesc(
            UUID subscriptionId, Pageable pageable);
}
