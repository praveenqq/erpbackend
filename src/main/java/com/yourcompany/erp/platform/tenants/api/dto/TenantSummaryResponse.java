package com.yourcompany.erp.platform.tenants.api.dto;

import com.yourcompany.erp.platform.tenants.application.readmodel.TenantSummaryProjection;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class TenantSummaryResponse {

    private final UUID tenantId;
    private final String legalName;
    private final String displayName;
    private final String slug;
    private final String status;
    private final String type;
    private final String planCode;
    private final String subscriptionStatus;
    private final long enabledModuleCount;
    private final List<String> enabledModules;
    private final Instant createdAt;
    private final String healthStatus;

    public static TenantSummaryResponse from(TenantSummaryProjection p) {
        return TenantSummaryResponse.builder()
                .tenantId(p.tenantId())
                .legalName(p.legalName())
                .displayName(p.displayName())
                .slug(p.slug())
                .status(p.status() != null ? p.status().name() : null)
                .type(p.type() != null ? p.type().name() : null)
                .planCode(p.planCode())
                .subscriptionStatus(p.subscriptionStatus() != null ? p.subscriptionStatus().name() : null)
                .enabledModuleCount(p.enabledModuleCount())
                .enabledModules(p.enabledModules())
                .createdAt(p.createdAt())
                .healthStatus(p.healthStatus())
                .build();
    }
}
