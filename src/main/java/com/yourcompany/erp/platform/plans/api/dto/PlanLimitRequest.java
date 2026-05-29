package com.yourcompany.erp.platform.plans.api.dto;

import com.yourcompany.erp.platform.plans.domain.LimitEnforcementType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlanLimitRequest {

    @NotBlank
    private String limitCode;

    @NotNull
    private Long limitValue;

    private String limitType = "COUNT";

    @NotNull
    private LimitEnforcementType enforcementType = LimitEnforcementType.HARD_LIMIT;
}
