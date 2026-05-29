package com.yourcompany.erp.platform.messaging;

import com.yourcompany.erp.sharedkernel.events.DomainEvent;

/**
 * Marker for in-process integration event handlers (side effects across modules).
 */
public interface IntegrationEventHandler<T extends DomainEvent> {

    String eventType();

    void handle(T event);
}
