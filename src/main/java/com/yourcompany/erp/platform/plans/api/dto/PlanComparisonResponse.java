package com.yourcompany.erp.platform.plans.api.dto;

import com.yourcompany.erp.platform.plans.application.PlanQueryService;
import lombok.Value;

import java.util.List;

@Value
public class PlanComparisonResponse {

    List<PlanResponse> plans;

    public static PlanComparisonResponse from(PlanQueryService.PlanComparisonResult result) {
        return new PlanComparisonResponse(result.plans().stream()
                .map(e -> PlanResponse.fromPublic(e.plan(), e.snapshot()))
                .toList());
    }
}
