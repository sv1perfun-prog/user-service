package com.bigtech.user.interfaces.rest.dto;

import com.bigtech.user.domain.model.User;
import java.time.Instant;
import java.time.LocalDate;

public record UserResponse(Long id, String email, String fullName, LocalDate birthDate, Instant registeredAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.id(), user.email(), user.fullName(), user.birthDate(), user.registeredAt());
    }
}
