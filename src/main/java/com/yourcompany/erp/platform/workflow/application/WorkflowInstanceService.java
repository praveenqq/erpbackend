package com.yourcompany.erp.platform.workflow.application;

import com.yourcompany.erp.platform.workflow.domain.WorkflowInstance;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class WorkflowInstanceService {

    public WorkflowInstance start(UUID tenantId, String entityType, UUID entityId) {
        return new WorkflowInstance(UUID.randomUUID(), tenantId, entityType, entityId);
    }
}
