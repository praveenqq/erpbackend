package com.yourcompany.erp.platform.superadmin.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TenantStatusHistoryRepository extends JpaRepository<TenantStatusHistoryJpaEntity, UUID> {

    Page<TenantStatusHistoryJpaEntity> findByTenantIdOrderByCreatedAtDesc(UUID tenantId, Pageable pageable);
}
