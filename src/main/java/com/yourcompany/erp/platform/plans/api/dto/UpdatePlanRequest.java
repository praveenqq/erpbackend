package com.yourcompany.erp.platform.plans.api.dto;

import com.yourcompany.erp.platform.plans.domain.PlanVisibility;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdatePlanRequest {

    private String name;
    private String description;
    private PlanVisibility visibility;
    private Integer trialDays;
}
