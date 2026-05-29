package com.yourcompany.erp.platform.subscriptions.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SubscriptionRefundRepository extends JpaRepository<SubscriptionRefundJpaEntity, UUID> {
}
