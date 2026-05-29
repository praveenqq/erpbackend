package com.yourcompany.erp.tenancy.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserCompanyMembershipRepository extends JpaRepository<UserCompanyMembershipJpaEntity, UUID> {

    Optional<UserCompanyMembershipJpaEntity> findByUserIdAndTenantIdAndCompanyId(
            UUID userId, UUID tenantId, UUID companyId);

    List<UserCompanyMembershipJpaEntity> findByUserIdAndTenantIdAndStatus(
            UUID userId, UUID tenantId, String status);
}
