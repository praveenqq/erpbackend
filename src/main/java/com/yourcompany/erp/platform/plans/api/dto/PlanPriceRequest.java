package com.yourcompany.erp.platform.plans.api.dto;

import com.yourcompany.erp.platform.plans.domain.PlanBillingCycle;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PlanPriceRequest {

    @NotBlank
    private String currency;

    @NotNull
    private PlanBillingCycle billingCycle;

    @NotNull
    private BigDecimal amount;

    private String countryCode;
    private boolean taxInclusive;
    private int version = 1;
}
