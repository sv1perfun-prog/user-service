package com.bigtech.user.domain.exception;

public class WrongCurrentPasswordException extends RuntimeException {

    private static final String MESSAGE = "Current password is incorrect";

    public WrongCurrentPasswordException() {
        super(MESSAGE);
    }
}
