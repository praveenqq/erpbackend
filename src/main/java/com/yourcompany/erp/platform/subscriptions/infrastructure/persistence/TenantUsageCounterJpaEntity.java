package com.yourcompany.erp.platform.subscriptions.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tenant_usage_counters")
@Getter
@Setter
public class TenantUsageCounterJpaEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id = UUID.randomUUID();

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "counter_code", nullable = false, length = 64)
    private String counterCode;

    @Column(name = "period_key", nullable = false, length = 16)
    private String periodKey;

    @Column(name = "current_value", nullable = false)
    private long currentValue;

    @Column(name = "limit_value")
    private Long limitValue;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();
}
