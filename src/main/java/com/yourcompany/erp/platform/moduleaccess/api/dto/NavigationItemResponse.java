package com.yourcompany.erp.platform.moduleaccess.api.dto;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleType;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class NavigationItemResponse {
    ModuleCode moduleCode;
    String label;
    ModuleType moduleType;
    String routePath;
    boolean visible;
    boolean accessible;
    String blockedReason;
    String entitlementStatus;
}
