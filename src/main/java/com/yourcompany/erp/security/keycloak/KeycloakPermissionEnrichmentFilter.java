package com.yourcompany.erp.security.keycloak;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class KeycloakPermissionEnrichmentFilter extends OncePerRequestFilter {

    private final KeycloakPermissionEnrichmentService enrichmentService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            enrich(request, jwtAuth);
        }
        filterChain.doFilter(request, response);
    }

    private void enrich(HttpServletRequest request, JwtAuthenticationToken jwtAuth) {
        Jwt jwt = jwtAuth.getToken();
        enrichmentService.resolve(jwt.getSubject(), jwt).ifPresent(access -> {
            Claims claims = Jwts.claims()
                    .subject(access.userId().toString())
                    .add("tenant_id", access.tenantId().toString())
                    .add("email", access.email())
                    .add("permissions", access.permissions())
                    .add("roles", access.roles())
                    .build();
            request.setAttribute("jwt.claims", claims);

            var authorities = access.permissions().stream()
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());
            var enriched = new JwtAuthenticationToken(jwt, authorities);
            enriched.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(enriched);
        });
    }
}
