package com.yourcompany.erp.platform.moduleaccess.api.dto;

import com.yourcompany.erp.platform.moduleaccess.application.ModuleEntitlementQueryService;
import lombok.Value;

import java.util.List;

@Value
public class MeModulesResponse {
    List<ModuleAccessResponse> modules;

    public static MeModulesResponse from(List<ModuleEntitlementQueryService.ModuleAccessView> views) {
        return new MeModulesResponse(views.stream().map(ModuleAccessResponse::from).toList());
    }
}
