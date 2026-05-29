package com.yourcompany.erp.platform.tenants.api.dto;

import com.yourcompany.erp.platform.tenants.application.TenantUsageSnapshot;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class TenantUsageResponse {

    private final UUID tenantId;
    private final long enabledModuleCount;
    private final int userLimit;
    private final long fileStorageQuotaMb;

    public static TenantUsageResponse from(TenantUsageSnapshot snapshot) {
        return TenantUsageResponse.builder()
                .tenantId(snapshot.tenantId())
                .enabledModuleCount(snapshot.enabledModuleCount())
                .userLimit(snapshot.userLimit())
                .fileStorageQuotaMb(snapshot.fileStorageQuotaMb())
                .build();
    }
}
