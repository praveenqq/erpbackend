package com.yourcompany.erp.common.exception;

import com.yourcompany.erp.common.response.ApiErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void domainException_returnsBadRequest() {
        ResponseEntity<ApiErrorResponse> response = handler.handleBusiness(
                DomainException.of("Only submitted expenses can be approved"));
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("DOMAIN_RULE_VIOLATION", response.getBody().getCode());
    }
}
