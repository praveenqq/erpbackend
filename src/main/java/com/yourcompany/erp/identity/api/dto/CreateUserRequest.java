package com.yourcompany.erp.identity.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class CreateUserRequest {

    @NotBlank
    @Email
    private String email;

    private String firstName;
    private String lastName;
    private UUID companyId;
    private List<UUID> roleIds;
    private List<UUID> branchIds;
    private List<UUID> departmentIds;
}
