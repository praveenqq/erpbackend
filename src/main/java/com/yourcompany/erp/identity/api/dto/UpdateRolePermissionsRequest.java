package com.yourcompany.erp.identity.api.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UpdateRolePermissionsRequest {
    private List<String> permissionCodes;
}
