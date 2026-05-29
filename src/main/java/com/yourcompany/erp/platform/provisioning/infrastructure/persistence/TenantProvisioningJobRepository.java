package com.yourcompany.erp.platform.provisioning.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TenantProvisioningJobRepository extends JpaRepository<TenantProvisioningJobJpaEntity, UUID> {

    Optional<TenantProvisioningJobJpaEntity> findByTenantId(UUID tenantId);

    long countByStatus(com.yourcompany.erp.platform.tenants.domain.TenantSetupStatus status);
}
