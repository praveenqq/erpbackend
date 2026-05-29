package com.yourcompany.erp.platform.superadmin.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExtendTrialRequest {

    @Min(1)
    private int extraDays = 7;

    @NotBlank
    private String reason;
}
