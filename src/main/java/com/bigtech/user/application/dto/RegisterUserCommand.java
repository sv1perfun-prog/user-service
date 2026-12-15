package com.bigtech.user.application.dto;

import java.time.LocalDate;

/** Input of the user registration use case. */
public record RegisterUserCommand(
        String email,
        String password,
        String confirmPassword,
        String fullName,
        LocalDate birthDate
) {
}
