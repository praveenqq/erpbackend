package com.yourcompany.erp.platform.subscriptions.infrastructure.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionRepository extends JpaRepository<SubscriptionJpaEntity, UUID> {

    @Query("SELECT s FROM SubscriptionJpaEntity s WHERE s.tenantId = :tenantId AND s.current = true")
    Optional<SubscriptionJpaEntity> findCurrentByTenantId(@Param("tenantId") UUID tenantId);

    Optional<SubscriptionJpaEntity> findFirstByTenantIdOrderByCreatedAtDesc(UUID tenantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SubscriptionJpaEntity s WHERE s.id = :id")
    Optional<SubscriptionJpaEntity> findByIdForUpdate(@Param("id") UUID id);

    long countByStatus(com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus status);

    Optional<SubscriptionJpaEntity> findByProviderSubscriptionId(String providerSubscriptionId);

    List<SubscriptionJpaEntity> findByStatus(
            com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus status);

    List<SubscriptionJpaEntity> findByStatusAndRenewalAtBefore(
            com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus status, Instant before);

    List<SubscriptionJpaEntity> findByStatusInAndGracePeriodEndBefore(
            List<com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus> statuses, Instant before);
}
