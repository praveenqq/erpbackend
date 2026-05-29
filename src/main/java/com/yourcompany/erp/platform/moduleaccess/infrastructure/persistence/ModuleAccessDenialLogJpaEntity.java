package com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "module_access_denial_logs")
@Getter
@Setter
public class ModuleAccessDenialLogJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id")
    private UUID tenantId;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "module_code", nullable = false, length = 64)
    private String moduleCode;

    @Column(name = "feature_code", length = 128)
    private String featureCode;

    @Column(length = 512)
    private String endpoint;

    @Column(name = "denial_reason", nullable = false, length = 64)
    private String denialReason;

    @Column(name = "subscription_status", length = 32)
    private String subscriptionStatus;

    @Column(name = "entitlement_status", length = 32)
    private String entitlementStatus;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
}
