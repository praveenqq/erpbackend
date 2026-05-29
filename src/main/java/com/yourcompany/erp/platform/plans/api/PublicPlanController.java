package com.yourcompany.erp.platform.plans.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.plans.api.dto.PlanComparisonResponse;
import com.yourcompany.erp.platform.plans.api.dto.PlanResponse;
import com.yourcompany.erp.platform.plans.application.PlanQueryService;
import com.yourcompany.erp.platform.plans.internal.PlanInternalApi;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/v1/public/plans")
@RequiredArgsConstructor
public class PublicPlanController {

    private final PlanQueryService planQueryService;
    private final PlanInternalApi planInternalApi;

    @GetMapping
    public ApiResponse<List<PlanResponse>> list() {
        return ApiResponse.ok(planQueryService.listPublicPlans().stream()
                .map(e -> PlanResponse.fromPublic(e, planInternalApi.getActivePlanVersion(e.getCode())))
                .toList());
    }

    @GetMapping("/compare")
    public ApiResponse<PlanComparisonResponse> compare(@RequestParam String codes) {
        List<String> planCodes = Arrays.stream(codes.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
        return ApiResponse.ok(PlanComparisonResponse.from(planQueryService.compare(planCodes)));
    }

    @GetMapping("/{code}")
    public ApiResponse<PlanResponse> getByCode(@PathVariable String code) {
        var entity = planQueryService.getPublicByCode(code);
        return ApiResponse.ok(PlanResponse.fromPublic(entity, planInternalApi.getActivePlanVersion(code)));
    }
}
