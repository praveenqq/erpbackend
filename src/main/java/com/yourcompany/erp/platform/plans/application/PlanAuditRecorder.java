package com.yourcompany.erp.platform.plans.application;

import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanAuditLogJpaEntity;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanAuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PlanAuditRecorder {

    private final PlanAuditLogRepository auditLogRepository;

    public void record(UUID planId, UUID planVersionId, UUID actorUserId, String action,
                       String oldValueJson, String newValueJson, String reason) {
        PlanAuditLogJpaEntity log = new PlanAuditLogJpaEntity();
        log.setPlanId(planId);
        log.setPlanVersionId(planVersionId);
        log.setActorUserId(actorUserId);
        log.setAction(action);
        log.setOldValueJson(oldValueJson);
        log.setNewValueJson(newValueJson);
        log.setReason(reason);
        auditLogRepository.save(log);
    }
}
