package com.yourcompany.erp.identity.api.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.UUID;

@Value
@Builder
public class UserDetailResponse {
    UserResponse user;
    List<String> roleCodes;
    List<UUID> companyIds;
    List<UUID> branchIds;
    List<UUID> departmentIds;
    boolean tenantMembershipActive;
}
