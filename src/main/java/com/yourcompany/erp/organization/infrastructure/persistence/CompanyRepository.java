package com.yourcompany.erp.organization.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CompanyRepository extends JpaRepository<CompanyJpaEntity, UUID> {

    Optional<CompanyJpaEntity> findByTenantIdAndCode(UUID tenantId, String code);

    java.util.List<CompanyJpaEntity> findByTenantId(UUID tenantId);
}
