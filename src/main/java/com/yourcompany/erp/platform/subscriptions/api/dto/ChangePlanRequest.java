package com.yourcompany.erp.platform.subscriptions.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class ChangePlanRequest {

    @NotNull
    private UUID newPlanId;

    private String reason;
}
