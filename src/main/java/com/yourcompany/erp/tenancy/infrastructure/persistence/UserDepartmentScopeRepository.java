package com.yourcompany.erp.tenancy.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserDepartmentScopeRepository extends JpaRepository<UserDepartmentScopeJpaEntity, UUID> {

    List<UserDepartmentScopeJpaEntity> findByUserIdAndTenantId(UUID userId, UUID tenantId);
}
