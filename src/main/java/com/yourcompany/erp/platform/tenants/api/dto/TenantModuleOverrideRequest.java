package com.yourcompany.erp.platform.tenants.api.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TenantModuleOverrideRequest {

    private boolean enterpriseOverride = true;
    private String reason;
}
