package com.autoconnect.exception;

public class WarrantyExpiredException extends RuntimeException {
    public WarrantyExpiredException(String message) {
        super(message);
    }
}