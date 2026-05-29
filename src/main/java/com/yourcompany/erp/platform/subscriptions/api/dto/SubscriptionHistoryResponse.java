package com.yourcompany.erp.platform.subscriptions.api.dto;

import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionEventJpaEntity;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class SubscriptionHistoryResponse {

    UUID id;
    String eventType;
    UUID actorUserId;
    String oldValue;
    String newValue;
    String reason;
    Instant createdAt;

    public static SubscriptionHistoryResponse from(SubscriptionEventJpaEntity entity) {
        return SubscriptionHistoryResponse.builder()
                .id(entity.getId())
                .eventType(entity.getEventType())
                .actorUserId(entity.getActorUserId())
                .oldValue(entity.getOldValue())
                .newValue(entity.getNewValue())
                .reason(entity.getReason())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
