package com.yourcompany.erp.identity.api.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class RoleDetailResponse {
    RoleResponse role;
    List<String> permissionCodes;
}
