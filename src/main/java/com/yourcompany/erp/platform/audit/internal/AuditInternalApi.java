package com.yourcompany.erp.platform.audit.internal;

import com.yourcompany.erp.common.pagination.PageResponse;
import com.yourcompany.erp.platform.audit.infrastructure.persistence.AuditLogJpaEntity;
import com.yourcompany.erp.platform.audit.infrastructure.persistence.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AuditInternalApi {

    private final AuditLogRepository auditLogRepository;

    public PageResponse<AuditEntrySnapshot> findByTenantId(UUID tenantId, Pageable pageable) {
        Page<AuditLogJpaEntity> page = auditLogRepository.findByTenantIdOrderByCreatedAtDesc(tenantId, pageable);
        return PageResponse.from(page.map(e -> new AuditEntrySnapshot(
                e.getId(), e.getTenantId(), e.getUserId(), e.getAction(),
                e.getEntityType(), e.getEntityId(), e.getDetails(), e.getCreatedAt())));
    }

    public record AuditEntrySnapshot(
            UUID id,
            UUID tenantId,
            UUID userId,
            String action,
            String entityType,
            UUID entityId,
            String details,
            Instant createdAt) {
    }
}
