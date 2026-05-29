package com.yourcompany.erp.platform.tenants.application.usecase;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.moduleaccess.application.ModuleActivationService;
import com.yourcompany.erp.platform.moduleaccess.application.ModuleDeactivationService;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleAccessStatus;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementJpaEntity;
import com.yourcompany.erp.platform.tenants.internal.TenantInternalApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SetTenantModuleEntitlementUseCaseTest {

    @Mock
    private ModuleActivationService activationService;
    @Mock
    private ModuleDeactivationService deactivationService;
    @Mock
    private TenantInternalApi tenantInternalApi;

    @InjectMocks
    private SetTenantModuleEntitlementUseCase useCase;

    @Test
    void disableWithoutEnterpriseOverrideFails() {
        UUID tenantId = UUID.randomUUID();
        when(deactivationService.deactivate(eq(tenantId), eq(ModuleCode.EXPENSES), eq(false), isNull(), eq("test")))
                .thenThrow(new BusinessException("MODULE_DISABLE_REQUIRES_OVERRIDE", "override required"));

        assertThrows(BusinessException.class,
                () -> useCase.execute(tenantId, ModuleCode.EXPENSES, false, false, "test"));
    }

    @Test
    void enableCreatesEntitlement() {
        UUID tenantId = UUID.randomUUID();
        TenantModuleEntitlementJpaEntity ent = new TenantModuleEntitlementJpaEntity();
        ent.setStatus(ModuleAccessStatus.ENABLED);
        when(activationService.activate(eq(tenantId), eq(ModuleCode.EXPENSES), any(), isNull(), eq("enterprise"), isNull()))
                .thenReturn(ent);

        TenantModuleEntitlementJpaEntity result = useCase.execute(
                tenantId, ModuleCode.EXPENSES, true, true, "enterprise");

        assertEquals(ModuleAccessStatus.ENABLED, result.getStatus());
        verify(tenantInternalApi).publishEvent(any(), eq(tenantId));
    }
}
