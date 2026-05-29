package com.yourcompany.erp.platform.tenants.api.dto;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.tenants.application.TenantModulesSnapshot;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class TenantModulesResponse {

    private final UUID tenantId;
    private final List<ModuleCode> enabledModules;

    public static TenantModulesResponse from(TenantModulesSnapshot snapshot) {
        return TenantModulesResponse.builder()
                .tenantId(snapshot.tenantId())
                .enabledModules(snapshot.enabledModules())
                .build();
    }
}
