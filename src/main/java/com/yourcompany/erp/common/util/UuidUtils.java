package com.yourcompany.erp.common.util;

import java.util.UUID;

public final class UuidUtils {

    private UuidUtils() {
    }

    public static UUID parseOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return UUID.fromString(value);
    }
}
