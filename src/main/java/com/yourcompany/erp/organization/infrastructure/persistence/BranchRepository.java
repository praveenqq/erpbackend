package com.yourcompany.erp.organization.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BranchRepository extends JpaRepository<BranchJpaEntity, UUID> {

    Optional<BranchJpaEntity> findByTenantIdAndCompanyIdAndCode(UUID tenantId, UUID companyId, String code);

    java.util.List<BranchJpaEntity> findByTenantIdAndCompanyId(UUID tenantId, UUID companyId);
}
