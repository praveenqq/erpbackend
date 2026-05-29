package com.yourcompany.erp.platform.plans.infrastructure.persistence;

import com.yourcompany.erp.sharedkernel.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "plan_upgrade_rules")
@Getter
@Setter
public class PlanUpgradeRuleJpaEntity extends BaseEntity {

    @Column(name = "from_plan_id", nullable = false)
    private UUID fromPlanId;

    @Column(name = "to_plan_id", nullable = false)
    private UUID toPlanId;

    @Column(nullable = false)
    private boolean allowed = true;

    @Column(name = "proration_enabled", nullable = false)
    private boolean prorationEnabled = true;

    @Column(name = "effective_immediately", nullable = false)
    private boolean effectiveImmediately = true;
}
