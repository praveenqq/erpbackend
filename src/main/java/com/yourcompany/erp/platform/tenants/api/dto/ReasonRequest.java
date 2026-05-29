package com.yourcompany.erp.platform.tenants.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReasonRequest {

    @NotBlank
    private String reason;
}
