package com.yourcompany.erp.tenancy.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserBranchScopeRepository extends JpaRepository<UserBranchScopeJpaEntity, UUID> {

    List<UserBranchScopeJpaEntity> findByUserIdAndTenantId(UUID userId, UUID tenantId);
}
