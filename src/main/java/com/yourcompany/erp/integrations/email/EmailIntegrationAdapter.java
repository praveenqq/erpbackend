package com.yourcompany.erp.integrations.email;

import org.springframework.stereotype.Component;

@Component
public class EmailIntegrationAdapter {

    public void send(String to, String subject, String body) {
        // Wire SMTP or provider (SendGrid, SES) in production
    }
}
