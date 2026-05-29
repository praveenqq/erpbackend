package com.yourcompany.erp.platform.tenants.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TenantSettingsRepository extends JpaRepository<TenantSettingsJpaEntity, UUID> {

    Optional<TenantSettingsJpaEntity> findByTenantId(UUID tenantId);
}
