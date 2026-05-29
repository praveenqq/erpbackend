package com.yourcompany.erp.platform.superadmin.api;

import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.TenantStatusHistoryJpaEntity;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class TenantStatusHistoryResponse {

    UUID id;
    String oldStatus;
    String newStatus;
    UUID actorUserId;
    String reason;
    Instant createdAt;

    static TenantStatusHistoryResponse from(TenantStatusHistoryJpaEntity entity) {
        return TenantStatusHistoryResponse.builder()
                .id(entity.getId())
                .oldStatus(entity.getOldStatus())
                .newStatus(entity.getNewStatus())
                .actorUserId(entity.getActorUserId())
                .reason(entity.getReason())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
