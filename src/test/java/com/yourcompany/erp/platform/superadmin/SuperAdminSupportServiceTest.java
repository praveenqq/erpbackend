package com.yourcompany.erp.platform.superadmin;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.superadmin.application.SuperAdminSupportService;
import com.yourcompany.erp.platform.superadmin.domain.SupportSessionMode;
import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.SupportSessionRepository;
import com.yourcompany.erp.security.permission.PermissionCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class SuperAdminSupportServiceTest {

    @Mock
    private SupportSessionRepository supportSessionRepository;
    @Mock
    private com.yourcompany.erp.platform.superadmin.application.SuperAdminActionRecorder actionRecorder;

    @InjectMocks
    private SuperAdminSupportService supportService;

    @Test
    void writeModeRequiresDangerousPermission() {
        assertThrows(BusinessException.class, () -> supportService.startSession(
                UUID.randomUUID(), UUID.randomUUID(), SupportSessionMode.WRITE,
                "Debug issue", true, Set.of(PermissionCode.SUPER_ADMIN_IMPERSONATE)));
    }
}
