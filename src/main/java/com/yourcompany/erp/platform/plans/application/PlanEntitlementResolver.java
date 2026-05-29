package com.yourcompany.erp.platform.plans.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.plans.internal.PlanInternalApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PlanEntitlementResolver {

    private final PlanInternalApi planInternalApi;
    private final ObjectMapper objectMapper;

    public PlanSnapshot resolve(UUID planId) {
        return planInternalApi.resolve(planId);
    }

    public PlanSnapshot resolve(UUID planId, UUID planVersionId) {
        return planInternalApi.resolve(planId, planVersionId, null, null);
    }

    public String modulesToJson(List<ModuleCode> modules) {
        try {
            return objectMapper.writeValueAsString(modules.stream().map(Enum::name).toList());
        } catch (Exception ex) {
            return "[]";
        }
    }

    public String limitsToJson(Map<String, Long> limits) {
        try {
            return objectMapper.writeValueAsString(limits);
        } catch (Exception ex) {
            return "{}";
        }
    }
}
