package com.yourcompany.erp.platform.subscriptions.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddSubscriptionAddonRequest {

    @NotBlank
    private String addonCode;

    @NotBlank
    private String name;

    private String moduleCode;

    @Min(1)
    private int quantity = 1;
}
