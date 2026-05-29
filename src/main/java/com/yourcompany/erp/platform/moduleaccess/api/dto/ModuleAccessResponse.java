package com.yourcompany.erp.platform.moduleaccess.api.dto;

import com.yourcompany.erp.platform.moduleaccess.application.ModuleEntitlementQueryService;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class ModuleAccessResponse {
    ModuleCode moduleCode;
    boolean canAccess;
    String reasonCode;
    String reasonMessage;
    String entitlementStatus;
    String accessMode;
    String source;
    List<String> missingDependencies;

    public static ModuleAccessResponse from(ModuleEntitlementQueryService.ModuleAccessView view) {
        return ModuleAccessResponse.builder()
                .moduleCode(view.moduleCode())
                .canAccess(view.canAccess())
                .reasonCode(view.reasonCode())
                .reasonMessage(view.reasonMessage())
                .entitlementStatus(view.entitlementStatus())
                .accessMode(view.accessMode())
                .source(view.source())
                .missingDependencies(view.missingDependencies())
                .build();
    }
}
