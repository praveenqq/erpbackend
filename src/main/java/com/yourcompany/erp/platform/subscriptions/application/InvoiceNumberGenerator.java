package com.yourcompany.erp.platform.subscriptions.application;

import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class InvoiceNumberGenerator {

    private final AtomicLong sequence = new AtomicLong(System.currentTimeMillis() % 100000);

    public String next(UUID tenantId) {
        return "INV-" + tenantId.toString().substring(0, 8).toUpperCase()
                + "-" + sequence.incrementAndGet();
    }
}
