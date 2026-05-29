package com.yourcompany.erp.platform.tenants.application.policy;

import com.yourcompany.erp.common.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.regex.Pattern;

@Component
public class TenantSlugPolicy {

    private static final Pattern SLUG_PATTERN = Pattern.compile("^[a-z0-9]+(?:-[a-z0-9]+)*$");
    private static final Set<String> RESERVED = Set.of(
            "admin", "api", "app", "www", "support", "system", "root");

    public String normalize(String slug) {
        if (slug == null || slug.isBlank()) {
            throw new BusinessException("TENANT_SLUG_INVALID", "Slug is required");
        }
        String normalized = slug.toLowerCase().trim();
        validate(normalized);
        return normalized;
    }

    public void validate(String slug) {
        if (slug.length() < 3 || slug.length() > 100) {
            throw new BusinessException("TENANT_SLUG_INVALID", "Slug must be between 3 and 100 characters");
        }
        if (!SLUG_PATTERN.matcher(slug).matches()) {
            throw new BusinessException("TENANT_SLUG_INVALID",
                    "Slug must be lowercase alphanumeric with hyphens");
        }
        if (RESERVED.contains(slug)) {
            throw new BusinessException("TENANT_SLUG_RESERVED", "Slug is reserved: " + slug);
        }
    }

    public String deriveCode(String slug) {
        return slug.replace("-", "_").toUpperCase();
    }
}
