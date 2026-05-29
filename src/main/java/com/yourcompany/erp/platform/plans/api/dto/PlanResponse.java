package com.yourcompany.erp.platform.plans.api.dto;

import com.yourcompany.erp.platform.plans.application.PlanSnapshot;
import com.yourcompany.erp.platform.plans.domain.Plan;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanJpaEntity;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class PlanResponse {

    UUID id;
    String code;
    String name;
    String description;
    String visibility;
    String status;
    String planType;
    boolean isPublic;
    boolean isCustom;
    Integer trialDays;
    int currentVersion;
    Instant createdAt;
    Instant updatedAt;
    BigDecimal priceAmount;
    String currency;
    String billingCycle;
    List<String> modules;
    List<PlanLimitResponse> limits;

    public static PlanResponse from(Plan plan) {
        return PlanResponse.builder()
                .id(plan.getId())
                .code(plan.getCode())
                .name(plan.getName())
                .description(plan.getDescription())
                .visibility(plan.getVisibility().name())
                .status(plan.getStatus().name())
                .planType(plan.getPlanType().name())
                .isPublic(plan.isPublic())
                .isCustom(plan.isCustom())
                .trialDays(plan.getTrialDays())
                .currentVersion(plan.getCurrentVersion())
                .createdAt(plan.getCreatedAt())
                .updatedAt(plan.getUpdatedAt())
                .build();
    }

    public static PlanResponse fromPublic(PlanJpaEntity entity, PlanSnapshot snapshot) {
        return PlanResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .description(entity.getDescription())
                .visibility(entity.getVisibility())
                .status(entity.getStatus())
                .planType(entity.getPlanType())
                .isPublic(entity.isPublic())
                .isCustom(entity.isCustom())
                .trialDays(entity.getTrialDays())
                .currentVersion(entity.getCurrentVersion())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .priceAmount(snapshot.priceAmount())
                .currency(snapshot.currency())
                .billingCycle(snapshot.billingCycle())
                .modules(snapshot.modules().stream().map(Enum::name).toList())
                .limits(snapshot.limits().entrySet().stream()
                        .map(e -> new PlanLimitResponse(e.getKey(), e.getValue(), "COUNT", "HARD_LIMIT"))
                        .toList())
                .build();
    }
}
