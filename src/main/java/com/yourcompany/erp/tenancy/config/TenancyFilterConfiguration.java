package com.yourcompany.erp.tenancy.config;

import com.yourcompany.erp.tenancy.application.TenantContextEnrichmentService;
import com.yourcompany.erp.tenancy.application.TenantRlsSessionManager;
import com.yourcompany.erp.tenancy.filter.TenantContextFilter;
import com.yourcompany.erp.tenancy.resolver.CompositeTenantResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TenancyFilterConfiguration {

    @Bean
    public TenantContextFilter tenantContextFilter(
            CompositeTenantResolver tenantResolver,
            TenantContextEnrichmentService enrichmentService,
            TenantRlsSessionManager rlsSessionManager) {
        return new TenantContextFilter(tenantResolver, enrichmentService, rlsSessionManager);
    }
}
