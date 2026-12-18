package com.bigtech.user.domain.exception;

public class InvalidGoogleTokenException extends RuntimeException {

    public InvalidGoogleTokenException(final String message) {
        super(message);
    }
}
