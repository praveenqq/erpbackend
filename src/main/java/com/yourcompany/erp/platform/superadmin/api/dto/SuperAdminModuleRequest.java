package com.yourcompany.erp.platform.superadmin.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SuperAdminModuleRequest {

    @NotBlank
    private String reason;

    private boolean enterpriseOverride;
}
