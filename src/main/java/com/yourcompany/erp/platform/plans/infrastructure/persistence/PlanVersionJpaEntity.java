package com.yourcompany.erp.platform.plans.infrastructure.persistence;

import com.yourcompany.erp.sharedkernel.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "plan_versions")
@Getter
@Setter
public class PlanVersionJpaEntity extends BaseEntity {

    @Column(name = "plan_id", nullable = false)
    private UUID planId;

    @Column(nullable = false)
    private int version;

    @Column(nullable = false, length = 64)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(name = "billing_cycle", length = 32)
    private String billingCycle;

    @Column(name = "price_amount", precision = 19, scale = 4)
    private BigDecimal priceAmount;

    @Column(length = 8)
    private String currency;

    @Column(name = "included_modules", columnDefinition = "jsonb")
    private String includedModulesJson;

    @Column(name = "limits_json", columnDefinition = "jsonb")
    private String limitsJson;

    @Column(nullable = false)
    private boolean active = true;

    @Column(length = 32)
    private String status = "DRAFT";

    @Column(name = "effective_from")
    private Instant effectiveFrom;

    @Column(name = "effective_until")
    private Instant effectiveUntil;
}
