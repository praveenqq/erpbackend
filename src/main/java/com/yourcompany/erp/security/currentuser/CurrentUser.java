package com.yourcompany.erp.security.currentuser;

import java.util.Set;
import java.util.UUID;

public record CurrentUser(
        UUID userId,
        UUID tenantId,
        UUID companyId,
        Set<String> permissions) {
}
