package com.bigtech.user.domain.exception;

public class EmailAlreadyRegisteredException extends RuntimeException {

    private static final String MESSAGE_PREFIX = "Email is already registered: ";

    public EmailAlreadyRegisteredException(final String email) {
        super(MESSAGE_PREFIX + email);
    }
}
