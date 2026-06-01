package com.yourcompany.erp.organization.api.dto;

import com.yourcompany.erp.organization.infrastructure.persistence.BranchJpaEntity;
import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class BranchResponse {
    UUID id;
    UUID tenantId;
    UUID companyId;
    String code;
    String name;

    public static BranchResponse from(BranchJpaEntity entity) {
        return BranchResponse.builder()
                .id(entity.getId())
                .tenantId(entity.getTenantId())
                .companyId(entity.getCompanyId())
                .code(entity.getCode())
                .name(entity.getName())
                .build();
    }
}
