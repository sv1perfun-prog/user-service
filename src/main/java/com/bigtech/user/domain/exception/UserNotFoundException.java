package com.bigtech.user.domain.exception;

public class UserNotFoundException extends RuntimeException {

    private static final String MESSAGE_PREFIX = "User not found: ";

    public UserNotFoundException(final Long id) {
        super(MESSAGE_PREFIX + id);
    }
}
