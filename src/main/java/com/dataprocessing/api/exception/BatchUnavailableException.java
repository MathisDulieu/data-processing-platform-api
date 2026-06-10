package com.dataprocessing.api.exception;

public class BatchUnavailableException extends RuntimeException {

    public BatchUnavailableException(final String message) {
        super(message);
    }

    public BatchUnavailableException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
