package com.yourcompany.erp.platform.plans.infrastructure.persistence;

import com.yourcompany.erp.sharedkernel.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "plan_prices")
@Getter
@Setter
public class PlanPriceJpaEntity extends BaseEntity {

    @Column(name = "plan_version_id", nullable = false)
    private UUID planVersionId;

    @Column(nullable = false, length = 8)
    private String currency;

    @Column(name = "billing_cycle", nullable = false, length = 32)
    private String billingCycle;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(name = "country_code", length = 8)
    private String countryCode;

    @Column(name = "tax_inclusive", nullable = false)
    private boolean taxInclusive;
}
