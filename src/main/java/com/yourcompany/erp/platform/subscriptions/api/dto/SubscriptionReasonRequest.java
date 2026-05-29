package com.yourcompany.erp.platform.subscriptions.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubscriptionReasonRequest {

    @NotBlank
    private String reason;

    private boolean immediate = true;
}
