package com.yourcompany.erp.platform.provisioning.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.ProvisioningIdempotencyJpaEntity;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.ProvisioningIdempotencyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProvisioningIdempotencyService {

    private final ProvisioningIdempotencyRepository idempotencyRepository;

    @Transactional(readOnly = true)
    public UUID findExistingTenant(String idempotencyKey, String requestPayload) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return null;
        }
        return idempotencyRepository.findByIdempotencyKey(idempotencyKey)
                .map(record -> {
                    if (!record.getRequestHash().equals(hash(requestPayload))) {
                        throw new BusinessException("IDEMPOTENCY_CONFLICT",
                                "Idempotency key reused with different request payload");
                    }
                    return record.getTenantId();
                })
                .orElse(null);
    }

    @Transactional
    public void record(String idempotencyKey, UUID tenantId, String requestPayload) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return;
        }
        if (idempotencyRepository.findByIdempotencyKey(idempotencyKey).isPresent()) {
            return;
        }
        ProvisioningIdempotencyJpaEntity entity = new ProvisioningIdempotencyJpaEntity();
        entity.setIdempotencyKey(idempotencyKey);
        entity.setTenantId(tenantId);
        entity.setRequestHash(hash(requestPayload));
        idempotencyRepository.save(entity);
    }

    private String hash(String payload) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception ex) {
            return payload;
        }
    }
}
