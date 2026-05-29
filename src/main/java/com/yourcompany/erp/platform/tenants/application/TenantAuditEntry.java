package com.yourcompany.erp.platform.tenants.application;

import java.time.Instant;
import java.util.UUID;

public record TenantAuditEntry(
        UUID id,
        UUID tenantId,
        UUID userId,
        String action,
        String entityType,
        UUID entityId,
        String details,
        Instant createdAt) {
}
