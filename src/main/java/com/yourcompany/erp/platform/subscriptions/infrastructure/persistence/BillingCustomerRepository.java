package com.yourcompany.erp.platform.subscriptions.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BillingCustomerRepository extends JpaRepository<BillingCustomerJpaEntity, UUID> {

    Optional<BillingCustomerJpaEntity> findByTenantId(UUID tenantId);
}
