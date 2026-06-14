package com.dataprocessing.api.exception;

public class TransactionNotFoundException extends RuntimeException {

    public TransactionNotFoundException(final Long transactionId) {
        super("Transaction not found with id: " + transactionId);
    }
}
