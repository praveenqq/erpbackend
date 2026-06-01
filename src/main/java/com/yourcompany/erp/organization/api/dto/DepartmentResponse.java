package com.yourcompany.erp.organization.api.dto;

import com.yourcompany.erp.organization.infrastructure.persistence.DepartmentJpaEntity;
import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class DepartmentResponse {
    UUID id;
    UUID tenantId;
    UUID companyId;
    String code;
    String name;

    public static DepartmentResponse from(DepartmentJpaEntity entity) {
        return DepartmentResponse.builder()
                .id(entity.getId())
                .tenantId(entity.getTenantId())
                .companyId(entity.getCompanyId())
                .code(entity.getCode())
                .name(entity.getName())
                .build();
    }
}
