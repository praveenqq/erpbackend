package com.yourcompany.erp.platform.workflow.domain;

import java.util.UUID;

public class WorkflowInstance {

    private final UUID id;
    private final UUID tenantId;
    private final String entityType;
    private final UUID entityId;
    private ApprovalStatus status;

    public WorkflowInstance(UUID id, UUID tenantId, String entityType, UUID entityId) {
        this.id = id;
        this.tenantId = tenantId;
        this.entityType = entityType;
        this.entityId = entityId;
        this.status = ApprovalStatus.PENDING;
    }

    public void approve() {
        this.status = ApprovalStatus.APPROVED;
    }

    public void reject() {
        this.status = ApprovalStatus.REJECTED;
    }

    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public String getEntityType() { return entityType; }
    public UUID getEntityId() { return entityId; }
    public ApprovalStatus getStatus() { return status; }
}
