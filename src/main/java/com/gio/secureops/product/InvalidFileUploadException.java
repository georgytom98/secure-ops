package com.gio.secureops.product;

public class InvalidFileUploadException extends RuntimeException {
    
    public InvalidFileUploadException(String message) {
        super(message);
    }
}
