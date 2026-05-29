package com.yourcompany.erp.modules.expenses.api.dto;

import com.yourcompany.erp.modules.expenses.domain.ExpenseClaim;
import com.yourcompany.erp.modules.expenses.domain.ExpenseStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
public class ExpenseResponse {

    private final UUID id;
    private final String title;
    private final String currency;
    private final BigDecimal totalAmount;
    private final ExpenseStatus status;

    public static ExpenseResponse from(ExpenseClaim claim) {
        return ExpenseResponse.builder()
                .id(claim.getId())
                .title(claim.getTitle())
                .currency(claim.getCurrency())
                .totalAmount(claim.getTotalAmount())
                .status(claim.getStatus())
                .build();
    }
}
