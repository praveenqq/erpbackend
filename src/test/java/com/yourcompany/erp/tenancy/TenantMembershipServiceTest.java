package com.yourcompany.erp.tenancy;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.tenancy.application.TenantMembershipService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TenantMembershipServiceTest {

    @Mock
    private com.yourcompany.erp.tenancy.infrastructure.persistence.UserTenantMembershipRepository tenantMembershipRepository;

    @InjectMocks
    private TenantMembershipService membershipService;

    @Test
    void deniesAccessWhenMembershipMissing() {
        UUID userId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        when(tenantMembershipRepository.existsByUserIdAndTenantIdAndStatus(userId, tenantId, "ACTIVE"))
                .thenReturn(false);
        assertThrows(BusinessException.class, () -> membershipService.assertMembership(userId, tenantId));
    }
}
