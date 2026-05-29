package com.yourcompany.erp.platform.messaging.internal;

import com.yourcompany.erp.platform.messaging.outbox.OutboxEventPublisher;
import com.yourcompany.erp.platform.messaging.outbox.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxInternalApi {

    private final OutboxEventRepository outboxEventRepository;

    public long countPendingEvents() {
        return outboxEventRepository.findTop100ByStatusOrderByCreatedAtAsc(
                OutboxEventPublisher.STATUS_PENDING).size();
    }
}
