package com.yourcompany.erp.identity.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoleRepository extends JpaRepository<RoleJpaEntity, UUID> {

    Optional<RoleJpaEntity> findByTenantIdAndCode(UUID tenantId, String code);

    Optional<RoleJpaEntity> findByIdAndTenantId(UUID id, UUID tenantId);

    List<RoleJpaEntity> findByTenantIdOrderByNameAsc(UUID tenantId);
}
