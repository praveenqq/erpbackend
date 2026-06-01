package com.yourcompany.erp.platform.moduleaccess.api.dto;

import com.yourcompany.erp.security.currentuser.CurrentUser;
import lombok.Builder;
import lombok.Value;

import java.util.Set;
import java.util.UUID;

@Value
@Builder
public class MeProfileResponse {
    UUID userId;
    UUID tenantId;
    UUID companyId;
    Set<String> permissions;
    Set<String> roles;

    public static MeProfileResponse from(CurrentUser user) {
        return MeProfileResponse.builder()
                .userId(user.userId())
                .tenantId(user.tenantId())
                .companyId(user.companyId())
                .permissions(user.permissions())
                .roles(user.roleCodes())
                .build();
    }
}
