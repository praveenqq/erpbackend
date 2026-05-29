package com.yourcompany.erp.integrations.storage;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class StorageIntegrationAdapter {

    public String uploadReceipt(UUID tenantId, byte[] content, String filename) {
        return "s3://%s/receipts/%s".formatted(tenantId, filename);
    }
}
