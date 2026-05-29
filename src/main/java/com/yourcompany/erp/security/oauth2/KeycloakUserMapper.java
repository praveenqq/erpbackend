package com.yourcompany.erp.security.oauth2;

import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class KeycloakUserMapper {

    public UUID mapUserId(OidcUser user) {
        return UUID.fromString(user.getSubject());
    }

    public Map<String, Object> mapClaims(OidcUser user) {
        return user.getClaims();
    }
}
