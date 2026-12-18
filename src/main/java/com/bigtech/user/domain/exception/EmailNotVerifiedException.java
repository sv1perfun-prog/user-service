package com.bigtech.user.domain.exception;

public class EmailNotVerifiedException extends RuntimeException {

    private static final String MESSAGE = "Email is not verified. Check your inbox for the confirmation link.";

    public EmailNotVerifiedException() {
        super(MESSAGE);
    }
}
