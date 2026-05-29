package com.yourcompany.erp.platform.tenants.infrastructure.persistence;

import com.yourcompany.erp.common.exception.ResourceNotFoundException;
import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TenantPersistence {

    private final TenantRepository tenantRepository;
    private final TenantMapper tenantMapper;

    public Tenant save(Tenant tenant) {
        Optional<TenantJpaEntity> existing = tenantRepository.findById(tenant.getId());
        if (existing.isPresent()) {
            TenantJpaEntity entity = existing.get();
            tenantMapper.applyToEntity(tenant, entity);
            return tenantMapper.toDomain(tenantRepository.save(entity));
        }
        TenantJpaEntity created = tenantMapper.toNewEntity(tenant);
        return tenantMapper.toDomain(tenantRepository.save(created));
    }

    public Tenant getById(UUID id) {
        return tenantRepository.findById(id)
                .map(tenantMapper::toDomain)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", id));
    }

    public Optional<Tenant> findBySlug(String slug) {
        return tenantRepository.findBySlug(slug).map(tenantMapper::toDomain);
    }

    public Optional<Tenant> findByCode(String code) {
        return tenantRepository.findByCode(code).map(tenantMapper::toDomain);
    }

    public Page<Tenant> search(String query, TenantStatus status, Pageable pageable) {
        return tenantRepository.search(query, status, pageable).map(tenantMapper::toDomain);
    }

    public boolean existsBySlug(String slug) {
        return tenantRepository.existsBySlug(slug);
    }

    public boolean existsByCode(String code) {
        return tenantRepository.existsByCode(code);
    }
}
