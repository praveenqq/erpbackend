package com.yourcompany.erp.platform.superadmin.api.dto;

import com.yourcompany.erp.platform.superadmin.domain.SupportSessionMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StartSupportSessionRequest {

    @NotNull
    private SupportSessionMode mode = SupportSessionMode.READ_ONLY;

    @NotBlank
    private String reason;

    private boolean customerConsent;
}
