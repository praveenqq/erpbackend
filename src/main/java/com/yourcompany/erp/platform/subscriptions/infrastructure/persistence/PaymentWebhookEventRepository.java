package com.yourcompany.erp.platform.subscriptions.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PaymentWebhookEventRepository extends JpaRepository<PaymentWebhookEventJpaEntity, UUID> {

    boolean existsByProviderAndProviderEventId(String provider, String providerEventId);

    List<PaymentWebhookEventJpaEntity> findByStatusAndAttemptCountLessThan(String status, int maxAttempts);

    long countByStatus(String status);
}
