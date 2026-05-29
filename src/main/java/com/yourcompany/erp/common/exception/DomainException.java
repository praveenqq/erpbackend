package com.yourcompany.erp.common.exception;

/**
 * Business rule violation from domain layer. Mapped to 400, not 500.
 */
public class DomainException extends BusinessException {

    public DomainException(String code, String message) {
        super(code, message);
    }

    public static DomainException of(String message) {
        return new DomainException("DOMAIN_RULE_VIOLATION", message);
    }
}
