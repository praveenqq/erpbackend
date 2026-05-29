package com.yourcompany.erp.platform.superadmin;

import com.yourcompany.erp.platform.superadmin.application.SuperAdminActionRecorder;
import com.yourcompany.erp.platform.superadmin.domain.SuperAdminActionType;
import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.SuperAdminActionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SuperAdminActionRecorderTest {

    @Mock
    private SuperAdminActionRepository actionRepository;

    @InjectMocks
    private SuperAdminActionRecorder recorder;

    @Test
    void recordsActionWithReason() {
        UUID actor = UUID.randomUUID();
        UUID tenant = UUID.randomUUID();
        recorder.record(actor, SuperAdminActionType.TENANT_STATUS_CHANGED, tenant,
                "TENANT", tenant, "Non-payment", "ACTIVE", "SUSPENDED");
        ArgumentCaptor<com.yourcompany.erp.platform.superadmin.infrastructure.persistence.SuperAdminActionJpaEntity> captor =
                ArgumentCaptor.forClass(com.yourcompany.erp.platform.superadmin.infrastructure.persistence.SuperAdminActionJpaEntity.class);
        verify(actionRepository).save(captor.capture());
        assertEquals("Non-payment", captor.getValue().getReason());
        assertEquals(SuperAdminActionType.TENANT_STATUS_CHANGED.name(), captor.getValue().getActionType());
    }
}
