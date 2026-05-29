package com.yourcompany.erp.modules.expenses;

import com.yourcompany.erp.modules.expenses.domain.ExpenseStatus;
import com.yourcompany.erp.modules.expenses.infrastructure.persistence.ExpenseClaimJpaEntity;
import com.yourcompany.erp.modules.expenses.infrastructure.persistence.ExpenseClaimRepository;
import com.yourcompany.erp.modules.expenses.infrastructure.persistence.ExpenseLineItemJpaEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@ActiveProfiles("test")
class ExpenseTenantIsolationTest {

    @Autowired
    private ExpenseClaimRepository expenseClaimRepository;

    @Test
    void findByIdAndTenantId_onlyReturnsMatchingTenant() {
        UUID tenantA = UUID.randomUUID();
        UUID tenantB = UUID.randomUUID();
        UUID employeeId = UUID.randomUUID();

        ExpenseClaimJpaEntity claimA = buildClaim(tenantA, employeeId, "Trip A");
        ExpenseClaimJpaEntity claimB = buildClaim(tenantB, employeeId, "Trip B");
        expenseClaimRepository.save(claimA);
        expenseClaimRepository.save(claimB);

        assertTrue(expenseClaimRepository.findByIdAndTenantId(claimA.getId(), tenantA).isPresent());
        assertFalse(expenseClaimRepository.findByIdAndTenantId(claimA.getId(), tenantB).isPresent());
        assertFalse(expenseClaimRepository.findByIdAndTenantId(claimB.getId(), tenantA).isPresent());
    }

    private ExpenseClaimJpaEntity buildClaim(UUID tenantId, UUID employeeId, String title) {
        ExpenseClaimJpaEntity claim = new ExpenseClaimJpaEntity();
        claim.setTenantId(tenantId);
        claim.setEmployeeId(employeeId);
        claim.setTitle(title);
        claim.setCurrency("USD");
        claim.setTotalAmount(new BigDecimal("100.00"));
        claim.setStatus(ExpenseStatus.DRAFT);

        ExpenseLineItemJpaEntity line = new ExpenseLineItemJpaEntity();
        line.setExpenseClaim(claim);
        line.setCategory("TRAVEL");
        line.setDescription("Taxi");
        line.setAmount(new BigDecimal("100.00"));
        line.setExpenseDate(LocalDate.now());
        claim.getLineItems().add(line);
        return claim;
    }
}
