package com.yourcompany.erp.platform.tenants.application.usecase;

import com.yourcompany.erp.common.pagination.PageResponse;
import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import com.yourcompany.erp.platform.tenants.infrastructure.persistence.TenantPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class ListTenantsUseCase {

    private final TenantPersistence tenantPersistence;

    @Transactional(readOnly = true)
    public PageResponse<Tenant> execute(String query, TenantStatus status, Pageable pageable) {
        Page<Tenant> page = tenantPersistence.search(query, status, pageable);
        return PageResponse.from(page);
    }
}
