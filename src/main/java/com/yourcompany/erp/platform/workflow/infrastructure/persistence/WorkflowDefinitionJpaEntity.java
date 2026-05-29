package com.yourcompany.erp.platform.workflow.infrastructure.persistence;

import com.yourcompany.erp.sharedkernel.entity.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "workflow_definitions")
@Getter
@Setter
public class WorkflowDefinitionJpaEntity extends TenantScopedEntity {

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(name = "module_code", nullable = false)
    private String moduleCode;

    @Column(nullable = false)
    private boolean active = true;
}
