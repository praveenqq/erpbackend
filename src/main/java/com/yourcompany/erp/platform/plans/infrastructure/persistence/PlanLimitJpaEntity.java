package com.yourcompany.erp.platform.plans.infrastructure.persistence;

import com.yourcompany.erp.sharedkernel.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "plan_limits")
@Getter
@Setter
public class PlanLimitJpaEntity extends BaseEntity {

    @Column(name = "plan_version_id", nullable = false)
    private UUID planVersionId;

    @Column(name = "limit_code", nullable = false, length = 64)
    private String limitCode;

    @Column(name = "limit_value", nullable = false)
    private long limitValue;

    @Column(name = "limit_type", nullable = false, length = 32)
    private String limitType = "COUNT";

    @Column(name = "enforcement_type", nullable = false, length = 32)
    private String enforcementType = "HARD_LIMIT";
}
