package com.yourcompany.erp.modules.employees.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class CreateEmployeeRequest {

    @NotNull
    private UUID companyId;

    @NotBlank
    private String employeeCode;

    @NotBlank
    private String fullName;

    private String email;

    private UUID departmentId;
}
