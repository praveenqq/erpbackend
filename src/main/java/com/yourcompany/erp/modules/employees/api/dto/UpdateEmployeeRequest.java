package com.yourcompany.erp.modules.employees.api.dto;

import com.yourcompany.erp.modules.employees.domain.EmployeeStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class UpdateEmployeeRequest {

    @NotBlank
    private String fullName;

    private String email;
    private UUID departmentId;
    private EmployeeStatus status;
}
