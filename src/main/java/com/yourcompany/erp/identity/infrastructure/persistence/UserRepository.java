package com.yourcompany.erp.identity.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserJpaEntity, UUID> {

    Optional<UserJpaEntity> findByKeycloakSubject(String keycloakSubject);

    Optional<UserJpaEntity> findFirstByEmailIgnoreCase(String email);

    Optional<UserJpaEntity> findByTenantIdAndEmailIgnoreCase(UUID tenantId, String email);

    boolean existsByTenantIdAndEmailIgnoreCase(UUID tenantId, String email);

    Optional<UserJpaEntity> findByIdAndTenantId(UUID id, UUID tenantId);

    Page<UserJpaEntity> findByTenantId(UUID tenantId, Pageable pageable);

    @Query("""
            SELECT u FROM UserJpaEntity u
            WHERE u.tenantId = :tenantId
              AND (:q IS NULL OR :q = ''
                   OR lower(u.email) LIKE lower(concat('%', :q, '%'))
                   OR lower(coalesce(u.firstName, '')) LIKE lower(concat('%', :q, '%'))
                   OR lower(coalesce(u.lastName, '')) LIKE lower(concat('%', :q, '%')))
            """)
    Page<UserJpaEntity> search(@Param("tenantId") UUID tenantId, @Param("q") String q, Pageable pageable);
}
