package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.platform.moduleaccess.domain.EntitlementSource;
import com.yourcompany.erp.platform.moduleaccess.domain.FeatureCode;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.EntitlementAuditLogJpaEntity;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.EntitlementAuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EntitlementAuditService {

    private final EntitlementAuditLogRepository auditLogRepository;

    public void recordModuleChange(UUID tenantId, ModuleCode moduleCode, String action,
                                   String oldStatus, String newStatus, EntitlementSource source,
                                   UUID changedBy, String reason) {
        EntitlementAuditLogJpaEntity log = baseLog(tenantId, moduleCode != null ? moduleCode.name() : null, action);
        log.setOldStatus(oldStatus);
        log.setNewStatus(newStatus);
        log.setChangeSource(source != null ? source.name() : null);
        log.setChangedBy(changedBy);
        log.setReason(reason);
        auditLogRepository.save(log);
    }

    public void recordFeatureChange(UUID tenantId, ModuleCode moduleCode, FeatureCode featureCode,
                                    String action, String oldStatus, String newStatus,
                                    UUID changedBy, String reason) {
        EntitlementAuditLogJpaEntity log = baseLog(tenantId, moduleCode.name(), action);
        log.setFeatureCode(featureCode.name());
        log.setOldStatus(oldStatus);
        log.setNewStatus(newStatus);
        log.setChangedBy(changedBy);
        log.setReason(reason);
        auditLogRepository.save(log);
    }

    public void recordAccessDenied(UUID tenantId, ModuleCode moduleCode, String reason) {
        EntitlementAuditLogJpaEntity log = baseLog(tenantId, moduleCode.name(), "MODULE_ACCESS_DENIED");
        log.setReason(reason);
        auditLogRepository.save(log);
    }

    public List<EntitlementAuditLogJpaEntity> getAuditLog(UUID tenantId) {
        return auditLogRepository.findByTenantIdOrderByCreatedAtDesc(tenantId);
    }

    private EntitlementAuditLogJpaEntity baseLog(UUID tenantId, String moduleCode, String action) {
        EntitlementAuditLogJpaEntity log = new EntitlementAuditLogJpaEntity();
        log.setTenantId(tenantId);
        log.setModuleCode(moduleCode);
        log.setAction(action);
        return log;
    }
}
