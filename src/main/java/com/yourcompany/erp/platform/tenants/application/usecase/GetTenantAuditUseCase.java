package com.yourcompany.erp.platform.tenants.application.usecase;

import com.yourcompany.erp.common.pagination.PageResponse;
import com.yourcompany.erp.platform.audit.internal.AuditInternalApi;
import com.yourcompany.erp.platform.tenants.application.TenantAuditEntry;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetTenantAuditUseCase {

    private final AuditInternalApi auditInternalApi;

    @Transactional(readOnly = true)
    public PageResponse<TenantAuditEntry> execute(UUID tenantId, Pageable pageable) {
        PageResponse<AuditInternalApi.AuditEntrySnapshot> page = auditInternalApi.findByTenantId(tenantId, pageable);
        return new PageResponse<>(
                page.getContent().stream()
                        .map(e -> new TenantAuditEntry(
                                e.id(), e.tenantId(), e.userId(), e.action(),
                                e.entityType(), e.entityId(), e.details(), e.createdAt()))
                        .toList(),
                page.getPage(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
