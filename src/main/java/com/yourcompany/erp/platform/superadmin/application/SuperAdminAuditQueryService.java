package com.yourcompany.erp.platform.superadmin.application;

import com.yourcompany.erp.common.pagination.PageResponse;
import com.yourcompany.erp.platform.audit.internal.AuditInternalApi;
import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.SuperAdminActionJpaEntity;
import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.SuperAdminActionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SuperAdminAuditQueryService {

    private final SuperAdminActionRepository superAdminActionRepository;
    private final AuditInternalApi auditInternalApi;

    @Transactional(readOnly = true)
    public PageResponse<SuperAdminActionJpaEntity> searchSuperAdminActions(
            UUID tenantId, String actionType, Pageable pageable) {
        var page = superAdminActionRepository.search(tenantId, actionType, pageable);
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditInternalApi.AuditEntrySnapshot> searchTenantAudit(UUID tenantId, Pageable pageable) {
        return auditInternalApi.findByTenantId(tenantId, pageable);
    }
}
