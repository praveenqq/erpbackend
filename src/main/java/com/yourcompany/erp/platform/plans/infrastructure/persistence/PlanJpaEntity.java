package com.yourcompany.erp.platform.plans.infrastructure.persistence;

import com.yourcompany.erp.sharedkernel.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "plans")
@Getter
@Setter
public class PlanJpaEntity extends BaseEntity {

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 32)
    private String visibility = "PUBLIC";

    @Column(nullable = false, length = 32)
    private String status = "DRAFT";

    @Column(name = "plan_type", nullable = false, length = 32)
    private String planType = "STANDARD";

    @Column(name = "is_public", nullable = false)
    private boolean isPublic = true;

    @Column(name = "is_custom", nullable = false)
    private boolean isCustom = false;

    @Column(name = "trial_days")
    private Integer trialDays;

    @Column(name = "current_version", nullable = false)
    private int currentVersion = 1;

    @Column(name = "billing_cycle", length = 32)
    private String billingCycle;

    @Column(name = "price_amount", precision = 19, scale = 4)
    private BigDecimal priceAmount;

    @Column(length = 8)
    private String currency;
}
