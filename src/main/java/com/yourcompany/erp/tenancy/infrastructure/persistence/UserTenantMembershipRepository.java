package com.yourcompany.erp.tenancy.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserTenantMembershipRepository extends JpaRepository<UserTenantMembershipJpaEntity, UUID> {

    Optional<UserTenantMembershipJpaEntity> findByUserIdAndTenantId(UUID userId, UUID tenantId);

    List<UserTenantMembershipJpaEntity> findByUserIdAndStatus(UUID userId, String status);

    boolean existsByUserIdAndTenantIdAndStatus(UUID userId, UUID tenantId, String status);
}
