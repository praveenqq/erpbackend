package com.yourcompany.erp.platform.messaging.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourcompany.erp.sharedkernel.events.DomainEvent;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxEventPublisher {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_PUBLISHED = "PUBLISHED";

    private final OutboxEventRepository outboxEventRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final ObjectMapper objectMapper;

    @Transactional
    public void publish(UUID tenantId, String aggregateType, UUID aggregateId, DomainEvent event) {
        publish(tenantId, TenantContextHolder.companyId(), aggregateType, aggregateId, event, null);
    }

    @Transactional
    public void publish(UUID tenantId, UUID companyId, String aggregateType, UUID aggregateId,
                        DomainEvent event, UUID createdBy) {
        OutboxEventJpaEntity outbox = new OutboxEventJpaEntity();
        outbox.setTenantId(tenantId);
        outbox.setCompanyId(companyId);
        outbox.setEventType(event.eventType());
        outbox.setAggregateType(aggregateType);
        outbox.setAggregateId(aggregateId);
        outbox.setPayload(toJson(event));
        outbox.setStatus(STATUS_PENDING);
        outbox.setCreatedBy(createdBy != null ? createdBy : TenantContextHolder.userId());
        var ctx = TenantContextHolder.get();
        if (ctx != null && ctx.correlationId() != null) {
            outbox.setCorrelationId(ctx.correlationId());
        }
        outboxEventRepository.save(outbox);

        applicationEventPublisher.publishEvent(new TenantAwareDomainEventWrapper(tenantId, companyId, event));
        outbox.setStatus(STATUS_PUBLISHED);
        outbox.setPublishedAt(java.time.Instant.now());
        outboxEventRepository.save(outbox);
        log.debug("Published outbox event {} for aggregate {}/{}", event.eventType(), aggregateType, aggregateId);
    }

    private String toJson(DomainEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException ex) {
            return "{\"eventType\":\"" + event.eventType() + "\"}";
        }
    }

    public record TenantAwareDomainEventWrapper(UUID tenantId, UUID companyId, DomainEvent event) {
    }
}
