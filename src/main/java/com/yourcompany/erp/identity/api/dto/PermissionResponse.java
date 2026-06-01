package com.yourcompany.erp.identity.api.dto;

import com.yourcompany.erp.identity.infrastructure.persistence.PermissionJpaEntity;
import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class PermissionResponse {
    UUID id;
    String code;
    String description;

    public static PermissionResponse from(PermissionJpaEntity entity) {
        return PermissionResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .description(entity.getDescription())
                .build();
    }
}
