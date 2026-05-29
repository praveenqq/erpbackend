package com.yourcompany.erp.platform.superadmin.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface SuperAdminActionRepository extends JpaRepository<SuperAdminActionJpaEntity, UUID> {

    Page<SuperAdminActionJpaEntity> findByTargetTenantIdOrderByCreatedAtDesc(
            UUID targetTenantId, Pageable pageable);

    Page<SuperAdminActionJpaEntity> findByActorUserIdOrderByCreatedAtDesc(
            UUID actorUserId, Pageable pageable);

    @Query("SELECT a FROM SuperAdminActionJpaEntity a WHERE "
            + "(:tenantId IS NULL OR a.targetTenantId = :tenantId) "
            + "AND (:actionType IS NULL OR a.actionType = :actionType) "
            + "ORDER BY a.createdAt DESC")
    Page<SuperAdminActionJpaEntity> search(
            @Param("tenantId") UUID tenantId,
            @Param("actionType") String actionType,
            Pageable pageable);
}
