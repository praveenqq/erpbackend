package com.yourcompany.erp.platform.plans.api.dto;

import com.yourcompany.erp.platform.plans.domain.PlanType;
import com.yourcompany.erp.platform.plans.domain.PlanVisibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreatePlanRequest {

    @NotBlank
    private String code;

    @NotBlank
    private String name;

    private String description;

    @NotNull
    private PlanType planType = PlanType.STANDARD;

    @NotNull
    private PlanVisibility visibility = PlanVisibility.PUBLIC;

    private Integer trialDays;
}
