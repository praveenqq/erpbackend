package com.yourcompany.erp.platform.provisioning.infrastructure.persistence;

import com.yourcompany.erp.platform.tenants.domain.ProvisioningStep;
import com.yourcompany.erp.platform.tenants.domain.TenantSetupStatus;
import com.yourcompany.erp.sharedkernel.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tenant_provisioning_jobs")
@Getter
@Setter
public class TenantProvisioningJobJpaEntity extends BaseEntity {

    @Column(name = "tenant_id", nullable = false, unique = true)
    private UUID tenantId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TenantSetupStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_step", length = 64)
    private ProvisioningStep currentStep;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "completed_steps", columnDefinition = "jsonb")
    private String completedStepsJson = "[]";

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "plan_code", length = 64)
    private String planCode;
}
