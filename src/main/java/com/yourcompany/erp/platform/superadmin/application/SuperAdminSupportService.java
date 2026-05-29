package com.yourcompany.erp.platform.superadmin.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.common.exception.ResourceNotFoundException;
import com.yourcompany.erp.platform.superadmin.domain.SuperAdminActionType;
import com.yourcompany.erp.platform.superadmin.domain.SupportSessionMode;
import com.yourcompany.erp.platform.superadmin.domain.SupportSessionStatus;
import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.SupportSessionJpaEntity;
import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.SupportSessionRepository;
import com.yourcompany.erp.security.permission.PermissionCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SuperAdminSupportService {

    private static final int DEFAULT_SESSION_HOURS = 2;

    private final SupportSessionRepository supportSessionRepository;
    private final SuperAdminActionRecorder actionRecorder;

    @Transactional
    public SupportSessionJpaEntity startSession(UUID actorId, UUID tenantId, SupportSessionMode mode,
                                                String reason, boolean customerConsent,
                                                Set<String> permissions) {
        if (reason == null || reason.isBlank()) {
            throw new BusinessException("REASON_REQUIRED", "Support session reason is required");
        }
        if (mode == SupportSessionMode.WRITE
                && (permissions == null || !permissions.contains(PermissionCode.SUPER_ADMIN_DANGEROUS_ACTION))) {
            throw new BusinessException("FORBIDDEN", "Write support mode requires SUPER_ADMIN_DANGEROUS_ACTION");
        }
        endActiveSessions(actorId, tenantId);
        SupportSessionJpaEntity session = new SupportSessionJpaEntity();
        session.setActorUserId(actorId);
        session.setTargetTenantId(tenantId);
        session.setMode(mode.name());
        session.setStatus(SupportSessionStatus.ACTIVE.name());
        session.setReason(reason);
        session.setCustomerConsent(customerConsent);
        session.setExpiresAt(Instant.now().plusSeconds(DEFAULT_SESSION_HOURS * 3600L));
        session = supportSessionRepository.save(session);
        actionRecorder.record(actorId, SuperAdminActionType.SUPPORT_SESSION_STARTED, tenantId,
                "SUPPORT_SESSION", session.getId(), reason, null, mode.name());
        return session;
    }

    @Transactional
    public SupportSessionJpaEntity endSession(UUID sessionId, UUID actorId) {
        SupportSessionJpaEntity session = supportSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("SupportSession", sessionId));
        session.setStatus(SupportSessionStatus.ENDED.name());
        session.setEndedAt(Instant.now());
        session.setUpdatedAt(Instant.now());
        supportSessionRepository.save(session);
        actionRecorder.record(actorId, SuperAdminActionType.SUPPORT_SESSION_ENDED, session.getTargetTenantId(),
                "SUPPORT_SESSION", sessionId, null, session.getMode(), SupportSessionStatus.ENDED.name());
        return session;
    }

    @Transactional(readOnly = true)
    public List<SupportSessionJpaEntity> getActiveSessions(UUID tenantId) {
        return supportSessionRepository.findByTargetTenantIdAndStatus(tenantId, SupportSessionStatus.ACTIVE.name());
    }

    private void endActiveSessions(UUID actorId, UUID tenantId) {
        supportSessionRepository.findFirstByActorUserIdAndTargetTenantIdAndStatusOrderByCreatedAtDesc(
                actorId, tenantId, SupportSessionStatus.ACTIVE.name()).ifPresent(existing -> endSession(existing.getId(), actorId));
    }
}
