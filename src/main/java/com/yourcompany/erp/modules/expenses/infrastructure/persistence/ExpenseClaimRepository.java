package com.yourcompany.erp.modules.expenses.infrastructure.persistence;

import com.yourcompany.erp.sharedkernel.persistence.TenantScopedRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExpenseClaimRepository extends JpaRepository<ExpenseClaimJpaEntity, UUID>,
        TenantScopedRepository<ExpenseClaimJpaEntity, UUID> {

    @EntityGraph(attributePaths = "lineItems")
    Optional<ExpenseClaimJpaEntity> findByIdAndTenantId(UUID id, UUID tenantId);

    @EntityGraph(attributePaths = "lineItems")
    List<ExpenseClaimJpaEntity> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
}
