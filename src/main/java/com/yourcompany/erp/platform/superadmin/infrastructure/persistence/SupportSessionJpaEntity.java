package com.yourcompany.erp.platform.superadmin.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "support_sessions")
@Getter
@Setter
public class SupportSessionJpaEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id = UUID.randomUUID();

    @Column(name = "actor_user_id", nullable = false)
    private UUID actorUserId;

    @Column(name = "target_tenant_id", nullable = false)
    private UUID targetTenantId;

    @Column(nullable = false, length = 32)
    private String mode = "READ_ONLY";

    @Column(nullable = false, length = 32)
    private String status = "ACTIVE";

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reason;

    @Column(name = "customer_consent", nullable = false)
    private boolean customerConsent;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "ended_at")
    private Instant endedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();
}
