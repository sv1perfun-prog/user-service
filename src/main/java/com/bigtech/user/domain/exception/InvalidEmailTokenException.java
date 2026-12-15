package com.bigtech.user.domain.exception;

public class InvalidEmailTokenException extends RuntimeException {

    private static final String MESSAGE = "The link is invalid or has expired";

    public InvalidEmailTokenException() {
        super(MESSAGE);
    }
}
