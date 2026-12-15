package com.bigtech.user.domain.exception;

public class PasswordMismatchException extends RuntimeException {

    private static final String MESSAGE = "Password and confirmation do not match";

    public PasswordMismatchException() {
        super(MESSAGE);
    }
}
