package com.yourcompany.erp.security.jwt;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Optional;
import java.util.UUID;

@Component
public class JwtClaimsExtractor {

    private static final String BEARER = "Bearer ";

    public Optional<UUID> extractTenantId(HttpServletRequest request) {
        return extractClaims(request)
                .map(c -> c.get("tenant_id", String.class))
                .filter(StringUtils::hasText)
                .map(UUID::fromString);
    }

    public Optional<UUID> extractCompanyId(HttpServletRequest request) {
        return extractClaims(request)
                .map(c -> c.get("company_id", String.class))
                .filter(StringUtils::hasText)
                .map(UUID::fromString);
    }

    public Optional<UUID> extractUserId(HttpServletRequest request) {
        return extractClaims(request)
                .map(Claims::getSubject)
                .filter(StringUtils::hasText)
                .map(UUID::fromString);
    }

    public Optional<Claims> extractClaims(HttpServletRequest request) {
        return Optional.ofNullable(request.getAttribute("jwt.claims"))
                .filter(Claims.class::isInstance)
                .map(Claims.class::cast);
    }

    public Optional<String> extractBearerToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith(BEARER)) {
            return Optional.of(header.substring(BEARER.length()));
        }
        return Optional.empty();
    }
}
