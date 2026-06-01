package com.yourcompany.erp.identity.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RolePermissionRepository
        extends JpaRepository<RolePermissionJpaEntity, RolePermissionJpaEntity.RolePermissionId> {

    boolean existsByRoleIdAndPermissionId(UUID roleId, UUID permissionId);

    List<RolePermissionJpaEntity> findByRoleId(UUID roleId);

    void deleteByRoleId(UUID roleId);
}
