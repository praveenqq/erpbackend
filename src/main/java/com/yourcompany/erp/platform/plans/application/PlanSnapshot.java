package com.yourcompany.erp.platform.plans.application;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record PlanSnapshot(
        UUID planId,
        UUID planVersionId,
        String planCode,
        String planName,
        int planVersion,
        BigDecimal priceAmount,
        String currency,
        String billingCycle,
        List<ModuleCode> modules,
        Map<String, Long> limits) {
}
