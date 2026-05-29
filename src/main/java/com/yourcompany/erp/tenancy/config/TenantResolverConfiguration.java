package com.yourcompany.erp.tenancy.config;

import com.yourcompany.erp.tenancy.resolver.HeaderTenantResolver;
import com.yourcompany.erp.tenancy.resolver.JwtTenantResolver;
import com.yourcompany.erp.tenancy.resolver.SubdomainTenantResolver;
import com.yourcompany.erp.tenancy.resolver.TenantResolver;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * Resolver priority: JWT claim > subdomain > header (dev/admin only).
 */
@Configuration
public class TenantResolverConfiguration {

    @Bean
    public List<TenantResolver> orderedTenantResolvers(
            JwtTenantResolver jwtTenantResolver,
            ObjectProvider<SubdomainTenantResolver> subdomainTenantResolver,
            ObjectProvider<HeaderTenantResolver> headerTenantResolver) {
        List<TenantResolver> resolvers = new ArrayList<>();
        resolvers.add(jwtTenantResolver);
        subdomainTenantResolver.ifAvailable(resolvers::add);
        headerTenantResolver.ifAvailable(resolvers::add);
        return resolvers;
    }
}
