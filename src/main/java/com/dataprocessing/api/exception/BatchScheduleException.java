package com.dataprocessing.api.exception;

public class BatchScheduleException extends RuntimeException {

    public BatchScheduleException(final String message) {
        super(message);
    }

    public BatchScheduleException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
