package com.yourcompany.erp.modules.expenses.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class CreateExpenseRequest {

    @NotNull
    private UUID companyId;

    @NotNull
    private UUID employeeId;

    @NotBlank
    private String title;

    @NotBlank
    private String currency;

    @NotNull
    private List<ExpenseLineItemRequest> lineItems;
}
