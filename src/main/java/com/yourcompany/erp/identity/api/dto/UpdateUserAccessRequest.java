package com.yourcompany.erp.identity.api.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class UpdateUserAccessRequest {
    private List<UUID> roleIds;
    private UUID companyId;
    private List<UUID> branchIds;
    private List<UUID> departmentIds;
}
