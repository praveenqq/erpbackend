package com.yourcompany.erp.platform.superadmin.api.dto;

import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateTenantStatusRequest {

    @NotNull
    private TenantStatus status;

    @NotBlank
    private String reason;
}
