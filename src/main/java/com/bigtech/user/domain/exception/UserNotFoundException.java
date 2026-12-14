package com.bigtech.user.domain.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(final Long id) {
        super("User not found: " + id);
    }
}
