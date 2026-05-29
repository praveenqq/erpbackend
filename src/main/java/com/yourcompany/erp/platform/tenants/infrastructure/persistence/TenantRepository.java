package com.yourcompany.erp.platform.tenants.infrastructure.persistence;

import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface TenantRepository extends JpaRepository<TenantJpaEntity, UUID>,
        JpaSpecificationExecutor<TenantJpaEntity> {

    Optional<TenantJpaEntity> findBySlug(String slug);

    Optional<TenantJpaEntity> findByCode(String code);

    boolean existsBySlug(String slug);

    boolean existsByCode(String code);

    @Query("""
            SELECT t FROM TenantJpaEntity t
            WHERE (:q IS NULL OR :q = '' OR LOWER(t.displayName) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(t.legalName) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(t.slug) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(t.code) LIKE LOWER(CONCAT('%', :q, '%')))
            AND (:status IS NULL OR t.status = :status)
            """)
    Page<TenantJpaEntity> search(@Param("q") String query, @Param("status") TenantStatus status, Pageable pageable);

    boolean existsByLegalNameIgnoreCaseAndPrimaryContactEmailIgnoreCase(String legalName, String email);

    long countByStatus(TenantStatus status);
}
