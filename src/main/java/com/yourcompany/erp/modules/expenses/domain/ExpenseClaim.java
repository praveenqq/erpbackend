package com.yourcompany.erp.modules.expenses.domain;

import com.yourcompany.erp.common.exception.DomainException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ExpenseClaim {

    private final UUID id;
    private final UUID tenantId;
    private final UUID companyId;
    private final UUID employeeId;
    private ExpenseStatus status;
    private String title;
    private String currency;
    private BigDecimal totalAmount;
    private final List<ExpenseLineItem> lineItems = new ArrayList<>();
    private Instant submittedAt;

    public ExpenseClaim(UUID id, UUID tenantId, UUID companyId, UUID employeeId, String title, String currency) {
        this.id = id;
        this.tenantId = tenantId;
        this.companyId = companyId;
        this.employeeId = employeeId;
        this.title = title;
        this.currency = currency;
        this.status = ExpenseStatus.DRAFT;
        this.totalAmount = BigDecimal.ZERO;
    }

    public static ExpenseClaim reconstitute(UUID id, UUID tenantId, UUID companyId, UUID employeeId,
                                            String title, String currency, BigDecimal totalAmount,
                                            ExpenseStatus status, Instant submittedAt) {
        ExpenseClaim claim = new ExpenseClaim(id, tenantId, companyId, employeeId, title, currency);
        claim.totalAmount = totalAmount;
        claim.status = status;
        claim.submittedAt = submittedAt;
        return claim;
    }

    public void addLineItem(ExpenseLineItem item) {
        lineItems.add(item);
        totalAmount = totalAmount.add(item.amount());
    }

    public void submit() {
        if (status != ExpenseStatus.DRAFT) {
            throw DomainException.of("Only draft expenses can be submitted");
        }
        if (lineItems.isEmpty()) {
            throw DomainException.of("Expense must have at least one line item");
        }
        this.status = ExpenseStatus.SUBMITTED;
        this.submittedAt = Instant.now();
    }

    public void approve() {
        if (status != ExpenseStatus.SUBMITTED) {
            throw DomainException.of("Only submitted expenses can be approved");
        }
        this.status = ExpenseStatus.APPROVED;
    }

    public void reject() {
        if (status != ExpenseStatus.SUBMITTED) {
            throw DomainException.of("Only submitted expenses can be rejected");
        }
        this.status = ExpenseStatus.REJECTED;
    }

    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public UUID getCompanyId() { return companyId; }
    public UUID getEmployeeId() { return employeeId; }
    public ExpenseStatus getStatus() { return status; }
    public String getTitle() { return title; }
    public String getCurrency() { return currency; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public List<ExpenseLineItem> getLineItems() { return List.copyOf(lineItems); }
    public Instant getSubmittedAt() { return submittedAt; }
}
