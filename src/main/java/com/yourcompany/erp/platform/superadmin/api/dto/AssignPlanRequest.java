package com.yourcompany.erp.platform.superadmin.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class AssignPlanRequest {

    @NotNull
    private UUID planId;
}
