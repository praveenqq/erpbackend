package com.yourcompany.erp.organization.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DepartmentRepository extends JpaRepository<DepartmentJpaEntity, UUID> {

    Optional<DepartmentJpaEntity> findByTenantIdAndCompanyIdAndCode(UUID tenantId, UUID companyId, String code);

    java.util.List<DepartmentJpaEntity> findByTenantIdAndCompanyId(UUID tenantId, UUID companyId);
}
