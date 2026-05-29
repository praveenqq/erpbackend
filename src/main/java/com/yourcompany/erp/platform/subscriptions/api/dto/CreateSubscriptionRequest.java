package com.yourcompany.erp.platform.subscriptions.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class CreateSubscriptionRequest {

    @NotNull
    private UUID tenantId;

    @NotNull
    private UUID planId;

    private Integer trialDays;
}
