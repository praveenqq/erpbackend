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
@Table(name = "entitlement_audit_logs")
@Getter
@Setter
public class EntitlementAuditLogJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "module_code", length = 64)
    private String moduleCode;

    @Column(name = "feature_code", length = 128)
    private String featureCode;

    @Column(nullable = false, length = 64)
    private String action;

    @Column(name = "old_status", length = 32)
    private String oldStatus;

    @Column(name = "new_status", length = 32)
    private String newStatus;

    @Column(name = "old_value", columnDefinition = "jsonb")
    private String oldValueJson;

    @Column(name = "new_value", columnDefinition = "jsonb")
    private String newValueJson;

    @Column(name = "change_source", length = 32)
    private String changeSource;

    @Column(name = "changed_by")
    private UUID changedBy;

    private String reason;

    @Column(name = "ip_address", length = 64)
    private String ipAddress;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "correlation_id", length = 128)
    private String correlationId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
}
