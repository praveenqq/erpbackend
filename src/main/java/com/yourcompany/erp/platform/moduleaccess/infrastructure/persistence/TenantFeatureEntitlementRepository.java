package com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TenantFeatureEntitlementRepository extends JpaRepository<TenantFeatureEntitlementJpaEntity, UUID> {

    Optional<TenantFeatureEntitlementJpaEntity> findByTenantIdAndModuleCodeAndFeatureCode(
            UUID tenantId, String moduleCode, String featureCode);

    List<TenantFeatureEntitlementJpaEntity> findByTenantIdAndModuleCode(UUID tenantId, String moduleCode);

    List<TenantFeatureEntitlementJpaEntity> findByTenantId(UUID tenantId);
}
