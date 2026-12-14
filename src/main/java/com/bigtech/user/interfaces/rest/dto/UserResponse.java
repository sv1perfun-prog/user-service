package com.bigtech.user.interfaces.rest.dto;

import java.time.Instant;
import java.time.LocalDate;

public record UserResponse(
        Long id,
        String email,
        String fullName,
        LocalDate birthDate,
        Instant registeredAt
) {
}
