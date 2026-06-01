package com.yourcompany.erp.identity.api.dto;

import com.yourcompany.erp.identity.infrastructure.persistence.RoleJpaEntity;
import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class RoleResponse {
    UUID id;
    String code;
    String name;

    public static RoleResponse from(RoleJpaEntity entity) {
        return RoleResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .build();
    }
}
