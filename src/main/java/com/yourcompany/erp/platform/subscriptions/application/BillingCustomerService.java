package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.BillingCustomerJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.BillingCustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BillingCustomerService {

    private final BillingCustomerRepository billingCustomerRepository;

    @Transactional
    public BillingCustomerJpaEntity ensureCustomer(UUID tenantId, String email, String paymentProvider,
                                                     String providerCustomerId) {
        return billingCustomerRepository.findByTenantId(tenantId).orElseGet(() -> {
            BillingCustomerJpaEntity customer = new BillingCustomerJpaEntity();
            customer.setTenantId(tenantId);
            customer.setEmail(email);
            customer.setPaymentProvider(paymentProvider);
            customer.setProviderCustomerId(providerCustomerId);
            return billingCustomerRepository.save(customer);
        });
    }
}
