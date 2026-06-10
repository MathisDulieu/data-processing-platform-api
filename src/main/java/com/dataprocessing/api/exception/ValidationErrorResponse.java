package com.dataprocessing.api.exception;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Builder
public record ValidationErrorResponse(
    int status,
    String message,
    LocalDateTime timestamp,
    List<ValidationFieldError> errors
) {
}
