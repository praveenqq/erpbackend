package com.yourcompany.erp.tenancy;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.tenancy.annotation.TenantRequired;
import com.yourcompany.erp.tenancy.context.TenantContext;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import com.yourcompany.erp.tenancy.application.TenantContextEnrichmentService;
import com.yourcompany.erp.tenancy.guard.TenantOperationalGuard;
import com.yourcompany.erp.tenancy.interceptor.TenantRequiredInterceptor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.method.HandlerMethod;

import java.lang.reflect.Method;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;

class TenantRequiredInterceptorTest {

    private TenantOperationalGuard tenantOperationalGuard;
    private TenantContextEnrichmentService enrichmentService;
    private TenantRequiredInterceptor interceptor;

    @BeforeEach
    void setUp() {
        tenantOperationalGuard = mock(TenantOperationalGuard.class);
        enrichmentService = mock(TenantContextEnrichmentService.class);
        doNothing().when(tenantOperationalGuard).assertTenantOperational();
        doNothing().when(enrichmentService).validateCurrentContextMembership();
        interceptor = new TenantRequiredInterceptor(tenantOperationalGuard, enrichmentService);
    }

    @AfterEach
    void tearDown() {
        TenantContextHolder.clear();
    }

    @Test
    void blocksWhenTenantMissingOnAnnotatedHandler() throws Exception {
        HandlerMethod handlerMethod = handlerMethod(DummyController.class, "tenantEndpoint");
        assertThrows(BusinessException.class,
                () -> interceptor.preHandle(mock(), mock(), handlerMethod));
    }

    @Test
    void allowsWhenTenantPresent() throws Exception {
        TenantContextHolder.set(TenantContext.of(UUID.randomUUID()));
        HandlerMethod handlerMethod = handlerMethod(DummyController.class, "tenantEndpoint");
        assertDoesNotThrow(() -> interceptor.preHandle(mock(), mock(), handlerMethod));
    }

    private HandlerMethod handlerMethod(Class<?> type, String methodName) throws Exception {
        Method method = type.getDeclaredMethod(methodName);
        return new HandlerMethod(new DummyController(), method);
    }

    @TenantRequired
    static class DummyController {
        public void tenantEndpoint() {
        }
    }
}
