package com.yourcompany.erp.platform.audit.application;

import com.yourcompany.erp.modules.expenses.domain.event.ExpenseApprovedEvent;
import com.yourcompany.erp.platform.audit.infrastructure.persistence.AuditLogJpaEntity;
import com.yourcompany.erp.platform.audit.infrastructure.persistence.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class ExpenseApprovedAuditHandler {

    private final AuditLogRepository auditLogRepository;

    @EventListener
    @Transactional
    public void onExpenseApproved(ExpenseApprovedEvent event) {
        AuditLogJpaEntity log = new AuditLogJpaEntity();
        log.setTenantId(event.tenantId());
        log.setUserId(event.approvedBy());
        log.setAction("EXPENSE_APPROVED");
        log.setEntityType("EXPENSE");
        log.setEntityId(event.expenseId());
        log.setDetails("{\"eventType\":\"" + event.eventType() + "\"}");
        auditLogRepository.save(log);
    }
}
