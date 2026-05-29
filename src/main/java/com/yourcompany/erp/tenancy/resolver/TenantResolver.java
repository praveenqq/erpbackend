package com.yourcompany.erp.tenancy.resolver;

import com.yourcompany.erp.tenancy.context.TenantContext;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Optional;

public interface TenantResolver {

    Optional<TenantContext> resolve(HttpServletRequest request);
}
