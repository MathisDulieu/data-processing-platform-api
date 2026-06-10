package com.dataprocessing.api.exception;

public record ValidationFieldError(
    String field,
    String message
) {
}
