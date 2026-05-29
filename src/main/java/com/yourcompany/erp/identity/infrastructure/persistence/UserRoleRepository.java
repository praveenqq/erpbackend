package com.yourcompany.erp.identity.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository extends JpaRepository<UserRoleJpaEntity, UserRoleJpaEntity.UserRoleId> {

    boolean existsByUserIdAndRoleId(java.util.UUID userId, java.util.UUID roleId);
}
