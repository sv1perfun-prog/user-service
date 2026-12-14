package com.bigtech.user.domain.exception;

public class EmailAlreadyRegisteredException extends RuntimeException {

    public EmailAlreadyRegisteredException(final String email) {
        super("Email is already registered: " + email);
    }
}
