package com.yourcompany.erp.platform.provisioning.infrastructure.persistence;

import com.yourcompany.erp.sharedkernel.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "tenant_setup_progress")
@Getter
@Setter
public class TenantSetupProgressJpaEntity extends BaseEntity {

    @Column(name = "tenant_id", nullable = false, unique = true)
    private UUID tenantId;

    @Column(name = "setup_progress_percent", nullable = false)
    private int setupProgressPercent;

    @Column(name = "completed_steps_json", columnDefinition = "jsonb")
    private String completedStepsJson = "[]";

    @Column(name = "pending_steps_json", columnDefinition = "jsonb")
    private String pendingStepsJson = "[]";

    @Column(name = "blocking_steps_json", columnDefinition = "jsonb")
    private String blockingStepsJson = "[]";
}
