package com.yourcompany.erp.identity.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserRoleRepository extends JpaRepository<UserRoleJpaEntity, UserRoleJpaEntity.UserRoleId> {

    boolean existsByUserIdAndRoleId(UUID userId, UUID roleId);

    List<UserRoleJpaEntity> findByUserId(UUID userId);

    void deleteByUserId(UUID userId);
}
