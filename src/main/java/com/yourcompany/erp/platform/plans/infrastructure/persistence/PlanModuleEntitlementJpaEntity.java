package com.yourcompany.erp.platform.plans.infrastructure.persistence;

import com.yourcompany.erp.sharedkernel.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "plan_module_entitlements")
@Getter
@Setter
public class PlanModuleEntitlementJpaEntity extends BaseEntity {

    @Column(name = "plan_version_id", nullable = false)
    private UUID planVersionId;

    @Column(name = "module_code", nullable = false, length = 64)
    private String moduleCode;

    @Column(nullable = false, length = 32)
    private String status = "INCLUDED";

    @Column(name = "is_included", nullable = false)
    private boolean isIncluded = true;
}
