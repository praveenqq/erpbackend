package com.yourcompany.erp.platform.tenants.application;

import java.util.UUID;

public record TenantUsageSnapshot(
        UUID tenantId,
        long enabledModuleCount,
        int userLimit,
        long fileStorageQuotaMb) {
}
