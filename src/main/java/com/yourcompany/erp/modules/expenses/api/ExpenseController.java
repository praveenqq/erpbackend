package com.yourcompany.erp.modules.expenses.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.modules.expenses.api.dto.CreateExpenseRequest;
import com.yourcompany.erp.modules.expenses.api.dto.ExpenseLineItemRequest;
import com.yourcompany.erp.modules.expenses.api.dto.ExpenseResponse;
import com.yourcompany.erp.modules.expenses.application.ExpenseService;
import com.yourcompany.erp.modules.expenses.application.usecase.ApproveExpenseUseCase;
import com.yourcompany.erp.modules.expenses.application.usecase.RejectExpenseUseCase;
import com.yourcompany.erp.modules.expenses.application.usecase.SubmitExpenseUseCase;
import com.yourcompany.erp.modules.expenses.domain.ExpenseLineItem;
import com.yourcompany.erp.platform.moduleaccess.annotation.RequiresModule;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.TenantRequired;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/expenses")
@RequiredArgsConstructor
@TenantRequired
@RequiresModule(ModuleCode.EXPENSES)
public class ExpenseController {

    private final ExpenseService expenseService;
    private final SubmitExpenseUseCase submitExpenseUseCase;
    private final ApproveExpenseUseCase approveExpenseUseCase;
    private final RejectExpenseUseCase rejectExpenseUseCase;

    @GetMapping
    public ApiResponse<List<ExpenseResponse>> list() {
        return ApiResponse.ok(expenseService.listForTenant().stream().map(ExpenseResponse::from).toList());
    }

    @GetMapping("/{id}")
    public ApiResponse<ExpenseResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(ExpenseResponse.from(expenseService.getById(id)));
    }

    @PostMapping
    public ApiResponse<ExpenseResponse> create(@Valid @RequestBody CreateExpenseRequest request) {
        List<ExpenseLineItem> items = request.getLineItems().stream()
                .map(this::toLineItem)
                .toList();
        var claim = expenseService.create(
                request.getCompanyId(), request.getEmployeeId(),
                request.getTitle(), request.getCurrency(), items);
        return ApiResponse.ok(ExpenseResponse.from(claim));
    }

    @PostMapping("/{id}/submit")
    public ApiResponse<ExpenseResponse> submit(@PathVariable UUID id) {
        return ApiResponse.ok(ExpenseResponse.from(submitExpenseUseCase.execute(id)));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('" + PermissionCode.EXPENSE_APPROVE + "')")
    public ApiResponse<ExpenseResponse> approve(@PathVariable UUID id) {
        return ApiResponse.ok(ExpenseResponse.from(approveExpenseUseCase.execute(id)));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAuthority('" + PermissionCode.EXPENSE_APPROVE + "')")
    public ApiResponse<ExpenseResponse> reject(@PathVariable UUID id) {
        return ApiResponse.ok(ExpenseResponse.from(rejectExpenseUseCase.execute(id)));
    }

    private ExpenseLineItem toLineItem(ExpenseLineItemRequest req) {
        return new ExpenseLineItem(UUID.randomUUID(), req.getCategory(),
                req.getDescription(), req.getAmount(), req.getExpenseDate());
    }
}
