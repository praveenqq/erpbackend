package com.yourcompany.erp.platform.tenants.api.dto;

import com.yourcompany.erp.platform.tenants.domain.CompanySize;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateTenantProfileRequest {

    @NotBlank
    private String legalName;

    @NotBlank
    private String displayName;

    private String industry;
    private CompanySize companySize;
    private String primaryContactName;
    private String primaryContactEmail;
    private String primaryContactPhone;
    private String technicalContactName;
    private String technicalContactEmail;
    private String technicalContactPhone;
}
