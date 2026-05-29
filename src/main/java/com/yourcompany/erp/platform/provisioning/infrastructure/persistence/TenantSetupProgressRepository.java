package com.yourcompany.erp.platform.provisioning.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TenantSetupProgressRepository extends JpaRepository<TenantSetupProgressJpaEntity, UUID> {

    Optional<TenantSetupProgressJpaEntity> findByTenantId(UUID tenantId);
}
