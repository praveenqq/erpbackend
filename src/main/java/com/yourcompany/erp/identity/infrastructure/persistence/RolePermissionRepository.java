package com.yourcompany.erp.identity.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RolePermissionRepository
        extends JpaRepository<RolePermissionJpaEntity, RolePermissionJpaEntity.RolePermissionId> {

    boolean existsByRoleIdAndPermissionId(java.util.UUID roleId, java.util.UUID permissionId);
}
