package com.yourcompany.erp.organization.api.dto;

import com.yourcompany.erp.organization.infrastructure.persistence.CompanyJpaEntity;
import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class CompanyResponse {
    UUID id;
    UUID tenantId;
    String code;
    String name;

    public static CompanyResponse from(CompanyJpaEntity entity) {
        return CompanyResponse.builder()
                .id(entity.getId())
                .tenantId(entity.getTenantId())
                .code(entity.getCode())
                .name(entity.getName())
                .build();
    }
}
