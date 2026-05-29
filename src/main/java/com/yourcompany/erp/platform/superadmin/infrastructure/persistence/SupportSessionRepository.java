package com.yourcompany.erp.platform.superadmin.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SupportSessionRepository extends JpaRepository<SupportSessionJpaEntity, UUID> {

    List<SupportSessionJpaEntity> findByTargetTenantIdAndStatus(UUID tenantId, String status);

    List<SupportSessionJpaEntity> findByActorUserIdAndStatus(UUID actorUserId, String status);

    Optional<SupportSessionJpaEntity> findFirstByActorUserIdAndTargetTenantIdAndStatusOrderByCreatedAtDesc(
            UUID actorUserId, UUID tenantId, String status);
}
