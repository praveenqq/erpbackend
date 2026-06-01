package com.yourcompany.erp.identity.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PermissionRepository extends JpaRepository<PermissionJpaEntity, java.util.UUID> {

    java.util.Optional<PermissionJpaEntity> findByCode(String code);

    List<PermissionJpaEntity> findAllByOrderByCodeAsc();
}
