package com.yourcompany.erp.common.exception;

public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String resource, Object id) {
        super("NOT_FOUND", "%s not found: %s".formatted(resource, id));
    }
}
