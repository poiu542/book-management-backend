package com.aivle.bookapp.exception;

import java.time.Instant;
import java.util.Map;

public record ErrorResponse(
        Instant timestamp,
        int status,
        String code,
        String message,
        String method,
        String path,
        Map<String, String> errors
) {
}