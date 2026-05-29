package com.yourcompany.erp.platform.superadmin.application;

import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.TenantStatusHistoryJpaEntity;
import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.TenantStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TenantStatusHistoryRecorder {

    private final TenantStatusHistoryRepository historyRepository;

    public void record(UUID tenantId, String oldStatus, String newStatus, UUID actorUserId, String reason) {
        TenantStatusHistoryJpaEntity entry = new TenantStatusHistoryJpaEntity();
        entry.setTenantId(tenantId);
        entry.setOldStatus(oldStatus);
        entry.setNewStatus(newStatus);
        entry.setActorUserId(actorUserId);
        entry.setReason(reason);
        historyRepository.save(entry);
    }
}
