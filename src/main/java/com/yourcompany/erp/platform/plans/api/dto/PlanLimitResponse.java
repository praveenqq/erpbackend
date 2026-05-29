package com.yourcompany.erp.platform.plans.api.dto;

import lombok.Value;

@Value
public class PlanLimitResponse {
    String limitCode;
    long limitValue;
    String limitType;
    String enforcementType;
}
