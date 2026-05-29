package com.yourcompany.erp.platform.plans.api.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ConfigurePlanLimitsRequest {

    @NotEmpty
    private List<PlanLimitRequest> limits;

    private int version = 1;
}
