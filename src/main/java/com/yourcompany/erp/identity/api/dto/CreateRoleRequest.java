package com.yourcompany.erp.identity.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateRoleRequest {

    @NotBlank
    private String code;

    @NotBlank
    private String name;

    private List<String> permissionCodes;
}
