package com.yourcompany.erp.modules.expenses.infrastructure.persistence;

import com.yourcompany.erp.modules.expenses.domain.ExpenseStatus;
import com.yourcompany.erp.sharedkernel.entity.TenantScopedEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "expense_claims")
@Getter
@Setter
public class ExpenseClaimJpaEntity extends TenantScopedEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String currency;

    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExpenseStatus status;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @OneToMany(mappedBy = "expenseClaim", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ExpenseLineItemJpaEntity> lineItems = new ArrayList<>();
}
