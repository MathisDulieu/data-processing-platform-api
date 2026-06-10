package com.dataprocessing.api.exception;

public class UnsupportedFileTypeException extends RuntimeException {

    public UnsupportedFileTypeException(final String mimeType) {
        super("Unsupported file type: " + mimeType);
    }
}
