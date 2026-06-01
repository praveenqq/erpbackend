package com.yourcompany.erp.identity.api.dto;

import com.yourcompany.erp.identity.infrastructure.persistence.UserJpaEntity;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class UserResponse {
    UUID id;
    String email;
    String firstName;
    String lastName;
    String status;
    Instant createdAt;
    Instant updatedAt;

    public static UserResponse from(UserJpaEntity entity) {
        return UserResponse.builder()
                .id(entity.getId())
                .email(entity.getEmail())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
