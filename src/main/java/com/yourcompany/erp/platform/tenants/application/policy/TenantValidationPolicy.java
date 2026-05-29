package com.yourcompany.erp.platform.tenants.application.policy;

import com.yourcompany.erp.common.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.util.Currency;
import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class TenantValidationPolicy {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern COUNTRY = Pattern.compile("^[A-Z]{2}$");

    public void validateLegalName(String legalName) {
        if (legalName == null || legalName.isBlank()) {
            throw new BusinessException("TENANT_LEGAL_NAME_INVALID", "Legal name is required");
        }
        if (legalName.length() < 2 || legalName.length() > 255) {
            throw new BusinessException("TENANT_LEGAL_NAME_INVALID", "Legal name must be 2-255 characters");
        }
    }

    public void validateDisplayName(String displayName) {
        if (displayName == null || displayName.isBlank()) {
            throw new BusinessException("TENANT_DISPLAY_NAME_INVALID", "Display name is required");
        }
        if (displayName.length() < 2 || displayName.length() > 255) {
            throw new BusinessException("TENANT_DISPLAY_NAME_INVALID", "Display name must be 2-255 characters");
        }
    }

    public void validateEmail(String email) {
        if (email != null && !email.isBlank() && !EMAIL.matcher(email).matches()) {
            throw new BusinessException("TENANT_EMAIL_INVALID", "Invalid contact email");
        }
    }

    public void validateCountryCode(String countryCode) {
        if (countryCode != null && !countryCode.isBlank() && !COUNTRY.matcher(countryCode).matches()) {
            throw new BusinessException("TENANT_COUNTRY_INVALID", "Country code must be ISO 3166-1 alpha-2");
        }
    }

    public void validateCurrency(String currency) {
        if (currency == null || currency.isBlank()) {
            return;
        }
        try {
            Currency.getInstance(currency.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BusinessException("TENANT_CURRENCY_INVALID", "Invalid ISO currency: " + currency);
        }
    }

    public void validateTimezone(String timezone) {
        if (timezone == null || timezone.isBlank()) {
            return;
        }
        if (!ZoneId.getAvailableZoneIds().contains(timezone)) {
            throw new BusinessException("TENANT_TIMEZONE_INVALID", "Invalid IANA timezone: " + timezone);
        }
    }
}
