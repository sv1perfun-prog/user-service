package com.bigtech.user.interfaces.rest.dto;

import java.time.Instant;
import java.time.LocalDate;

import com.bigtech.user.domain.model.Role;

public record UserResponse(
        Long id,
        String email,
        String fullName,
        LocalDate birthDate,
        Instant registeredAt,
        Role role,
        boolean emailVerified
) {
}
