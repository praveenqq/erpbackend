package com.yourcompany.erp.platform.plans.api.dto;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PlanEntitlementRequest {

    @NotEmpty
    private List<ModuleCode> modules;

    private int version = 1;
}
