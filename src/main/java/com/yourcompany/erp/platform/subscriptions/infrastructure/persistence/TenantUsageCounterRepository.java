package com.yourcompany.erp.platform.subscriptions.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TenantUsageCounterRepository extends JpaRepository<TenantUsageCounterJpaEntity, UUID> {

    Optional<TenantUsageCounterJpaEntity> findByTenantIdAndCounterCodeAndPeriodKey(
            UUID tenantId, String counterCode, String periodKey);

    List<TenantUsageCounterJpaEntity> findByTenantIdAndPeriodKey(UUID tenantId, String periodKey);
}
