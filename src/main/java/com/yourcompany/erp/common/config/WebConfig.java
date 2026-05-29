package com.yourcompany.erp.common.config;

import com.yourcompany.erp.tenancy.interceptor.SystemOnlyInterceptor;
import com.yourcompany.erp.tenancy.interceptor.TenantRequiredInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final TenantRequiredInterceptor tenantRequiredInterceptor;
    private final SystemOnlyInterceptor systemOnlyInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(tenantRequiredInterceptor);
        registry.addInterceptor(systemOnlyInterceptor);
    }

    @Configuration
    @Profile("dev")
    static class DevCorsConfig implements WebMvcConfigurer {

        @Override
        public void addCorsMappings(CorsRegistry registry) {
            registry.addMapping("/**")
                    .allowedOriginPatterns("*")
                    .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                    .allowedHeaders("*");
        }
    }

    @Configuration
    @Profile("!dev & !test")
    @RequiredArgsConstructor
    static class ProductionCorsConfig implements WebMvcConfigurer {

        @Value("${erp.cors.allowed-origins}")
        private final String[] allowedOrigins;

        @Override
        public void addCorsMappings(CorsRegistry registry) {
            registry.addMapping("/**")
                    .allowedOrigins(allowedOrigins)
                    .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                    .allowedHeaders("Authorization", "Content-Type", "X-Tenant-Id")
                    .allowCredentials(true);
        }
    }
}
