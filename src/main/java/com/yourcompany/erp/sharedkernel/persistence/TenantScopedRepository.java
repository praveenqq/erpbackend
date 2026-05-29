package com.yourcompany.erp.sharedkernel.persistence;

import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Contract for tenant-owned persistence. Implementations must never expose findById(id) alone.
 */
@NoRepositoryBean
public interface TenantScopedRepository<T, ID> extends Repository<T, ID> {

    Optional<T> findByIdAndTenantId(ID id, UUID tenantId);
}
