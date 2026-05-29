package com.yourcompany.erp.platform.moduleaccess;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.moduleaccess.aspect.ModuleAccessAspect;
import com.yourcompany.erp.platform.moduleaccess.domain.EntitlementDenyReason;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.annotation.RequiresModule;
import com.yourcompany.erp.tenancy.context.TenantContext;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import com.yourcompany.erp.tenancy.guard.ModuleEntitlementGuard;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ModuleAccessAspectTest {

    @Mock
    private ModuleEntitlementGuard moduleEntitlementGuard;

    private ModuleAccessAspect moduleAccessAspect;

    @BeforeEach
    void setUp() {
        moduleAccessAspect = new ModuleAccessAspect(moduleEntitlementGuard);
    }

    @AfterEach
    void tearDown() {
        TenantContextHolder.clear();
    }

    @Test
    void blocksWhenModuleNotEnabled() {
        UUID tenantId = UUID.randomUUID();
        TenantContextHolder.set(TenantContext.of(tenantId));
        doThrow(new BusinessException(EntitlementDenyReason.MODULE_NOT_ENABLED.name(), "blocked"))
                .when(moduleEntitlementGuard).assertModuleEnabled(ModuleCode.EXPENSES);

        ProtectedService proxy = createProxy();
        assertThrows(BusinessException.class, proxy::createExpense);
    }

    @Test
    void allowsWhenModuleEnabled() {
        UUID tenantId = UUID.randomUUID();
        TenantContextHolder.set(TenantContext.of(tenantId));

        ProtectedService proxy = createProxy();
        proxy.createExpense();
        verify(moduleEntitlementGuard).assertModuleEnabled(ModuleCode.EXPENSES);
    }

    private ProtectedService createProxy() {
        AspectJProxyFactory factory = new AspectJProxyFactory(new ProtectedService());
        factory.addAspect(moduleAccessAspect);
        return factory.getProxy();
    }

    static class ProtectedService {
        @RequiresModule(ModuleCode.EXPENSES)
        public void createExpense() {
        }
    }
}
