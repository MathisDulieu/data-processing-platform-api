package com.dataprocessing.api.exception;

public class RejectedTransactionNotFoundException extends RuntimeException {

    public RejectedTransactionNotFoundException(final Long rejectedTransactionId) {
        super("Rejected transaction not found with id: " + rejectedTransactionId);
    }
}
