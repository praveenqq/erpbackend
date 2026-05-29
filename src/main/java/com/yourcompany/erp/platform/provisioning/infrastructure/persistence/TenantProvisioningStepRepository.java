package com.yourcompany.erp.platform.provisioning.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TenantProvisioningStepRepository extends JpaRepository<TenantProvisioningStepJpaEntity, UUID> {

    Optional<TenantProvisioningStepJpaEntity> findByTenantIdAndStepCode(UUID tenantId, String stepCode);

    List<TenantProvisioningStepJpaEntity> findByTenantIdOrderByCreatedAtAsc(UUID tenantId);
}
