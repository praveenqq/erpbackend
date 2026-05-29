package com.yourcompany.erp.platform.superadmin.application;

import com.yourcompany.erp.platform.superadmin.domain.SuperAdminActionType;
import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.SuperAdminActionJpaEntity;
import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.SuperAdminActionRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SuperAdminActionRecorder {

    private final SuperAdminActionRepository actionRepository;

    public void record(UUID actorUserId, SuperAdminActionType actionType, UUID targetTenantId,
                       String targetEntityType, UUID targetEntityId, String reason,
                       String beforeValue, String afterValue) {
        SuperAdminActionJpaEntity action = new SuperAdminActionJpaEntity();
        action.setActorUserId(actorUserId);
        action.setActionType(actionType.name());
        action.setTargetTenantId(targetTenantId);
        action.setTargetEntityType(targetEntityType);
        action.setTargetEntityId(targetEntityId);
        action.setReason(reason);
        action.setBeforeValue(beforeValue);
        action.setAfterValue(afterValue);
        action.setCorrelationId(MDC.get("correlationId"));
        captureRequestContext(action);
        actionRepository.save(action);
    }

    private void captureRequestContext(SuperAdminActionJpaEntity action) {
        var attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return;
        }
        HttpServletRequest request = attrs.getRequest();
        action.setIpAddress(request.getRemoteAddr());
        action.setUserAgent(request.getHeader("User-Agent"));
    }
}
