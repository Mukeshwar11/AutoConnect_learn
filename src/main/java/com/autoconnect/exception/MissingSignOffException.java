package com.autoconnect.exception;

public class MissingSignOffException extends RuntimeException {
    public MissingSignOffException(String message) {
        super(message);
    }
}