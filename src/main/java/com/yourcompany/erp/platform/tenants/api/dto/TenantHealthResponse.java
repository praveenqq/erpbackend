package com.yourcompany.erp.platform.tenants.api.dto;

import com.yourcompany.erp.platform.tenants.application.TenantHealthSnapshot;
import com.yourcompany.erp.platform.tenants.domain.TenantSetupStatus;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class TenantHealthResponse {

    private final UUID tenantId;
    private final TenantStatus tenantStatus;
    private final TenantSetupStatus setupStatus;
    private final String healthStatus;
    private final boolean subscriptionActive;
    private final String lastProvisioningError;

    public static TenantHealthResponse from(TenantHealthSnapshot snapshot) {
        return TenantHealthResponse.builder()
                .tenantId(snapshot.tenantId())
                .tenantStatus(snapshot.tenantStatus())
                .setupStatus(snapshot.setupStatus())
                .healthStatus(snapshot.healthStatus())
                .subscriptionActive(snapshot.subscriptionActive())
                .lastProvisioningError(snapshot.lastProvisioningError())
                .build();
    }
}
