package com.yourcompany.erp.security.dev;

import com.yourcompany.erp.security.config.DevSecurityProperties;
import com.yourcompany.erp.security.permission.PermissionCode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "erp.dev.enabled", havingValue = "true")
public class DevAuthenticationFilter extends OncePerRequestFilter {

    private static final List<String> ALL_PERMISSIONS = loadPermissionCodes();

    private final DevSecurityProperties devSecurityProperties;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7).trim();
            if (devSecurityProperties.getAuthToken().equals(token)) {
                Claims claims = Jwts.claims()
                        .subject(devSecurityProperties.getUserId().toString())
                        .add("tenant_id", devSecurityProperties.getTenantId().toString())
                        .add("permissions", ALL_PERMISSIONS)
                        .build();
                request.setAttribute("jwt.claims", claims);

                var authorities = ALL_PERMISSIONS.stream()
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());
                var authentication = new UsernamePasswordAuthenticationToken(
                        devSecurityProperties.getUserId(), null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }
        filterChain.doFilter(request, response);
    }

    private static List<String> loadPermissionCodes() {
        return Arrays.stream(PermissionCode.class.getDeclaredFields())
                .filter(field -> Modifier.isStatic(field.getModifiers())
                        && Modifier.isFinal(field.getModifiers())
                        && field.getType() == String.class)
                .map(field -> {
                    try {
                        return (String) field.get(null);
                    } catch (IllegalAccessException e) {
                        throw new IllegalStateException(e);
                    }
                })
                .toList();
    }
}
