package com.yourcompany.erp.platform.tenants.api.dto;

import com.yourcompany.erp.platform.tenants.application.TenantAuditEntry;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class TenantAuditResponse {

    private final UUID id;
    private final UUID tenantId;
    private final UUID userId;
    private final String action;
    private final String entityType;
    private final UUID entityId;
    private final String details;
    private final Instant createdAt;

    public static TenantAuditResponse from(TenantAuditEntry entry) {
        return TenantAuditResponse.builder()
                .id(entry.id())
                .tenantId(entry.tenantId())
                .userId(entry.userId())
                .action(entry.action())
                .entityType(entry.entityType())
                .entityId(entry.entityId())
                .details(entry.details())
                .createdAt(entry.createdAt())
                .build();
    }
}
