package com.dataprocessing.api.exception;

public class FileNotFoundException extends RuntimeException {

    public FileNotFoundException(final Long fileId) {
        super("File not found with id: " + fileId);
    }
}
