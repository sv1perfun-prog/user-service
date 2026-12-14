package com.bigtech.user.domain.model;

import java.time.Instant;
import java.time.LocalDate;

public record User(
        Long id,
        String email,
        String passwordHash,
        String fullName,
        LocalDate birthDate,
        Instant registeredAt
) {
}
