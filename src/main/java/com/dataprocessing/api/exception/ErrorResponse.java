package com.dataprocessing.api.exception;

import java.time.LocalDateTime;

public record ErrorResponse(
    int status,
    String message,
    LocalDateTime timestamp
) {
    public static ErrorResponse of(final int status, final String message) {
        return new ErrorResponse(status, message, LocalDateTime.now());
    }
}
