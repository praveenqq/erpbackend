package com.yourcompany.erp.platform.tenants.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class ChangeOwnerRequest {

    @NotNull
    private UUID ownerUserId;
}
