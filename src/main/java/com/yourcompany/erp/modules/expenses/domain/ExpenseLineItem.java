package com.yourcompany.erp.modules.expenses.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ExpenseLineItem(
        UUID id,
        String category,
        String description,
        BigDecimal amount,
        LocalDate expenseDate) {
}
