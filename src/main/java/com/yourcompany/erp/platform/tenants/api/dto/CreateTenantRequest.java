package com.yourcompany.erp.platform.tenants.api.dto;

import com.yourcompany.erp.platform.tenants.domain.TenantType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateTenantRequest {

    @NotBlank
    private String legalName;

    @NotBlank
    private String displayName;

    @NotBlank
    @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$", message = "Slug must be lowercase alphanumeric with hyphens")
    private String slug;

    @NotNull
    private TenantType type;

    private String countryCode;
    private String defaultCurrency;
    private String defaultTimezone;
    private String defaultLocale;
    private String primaryContactEmail;
    private String planCode;
    private String idempotencyKey;
}
