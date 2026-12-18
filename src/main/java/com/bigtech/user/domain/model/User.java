package com.bigtech.user.domain.model;

import java.time.Instant;
import java.time.LocalDate;

/**
 * A user account. {@code passwordHash}, {@code birthDate} and {@code googleSubject} are null
 * when they do not apply, for example a Google account has no password.
 */
public record User(
        Long id,
        String email,
        String passwordHash,
        String fullName,
        LocalDate birthDate,
        Instant registeredAt,
        Role role,
        boolean emailVerified,
        String googleSubject
) {

    public User copyWithRole(final Role newRole) {
        return new User(id, email, passwordHash, fullName, birthDate, registeredAt,
                newRole, emailVerified, googleSubject);
    }

    public User copyWithPasswordHash(final String newPasswordHash) {
        return new User(id, email, newPasswordHash, fullName, birthDate, registeredAt,
                role, emailVerified, googleSubject);
    }

    public User copyAsVerified() {
        return new User(id, email, passwordHash, fullName, birthDate, registeredAt,
                role, true, googleSubject);
    }

    public User copyWithGoogleSubject(final String newGoogleSubject) {
        return new User(id, email, passwordHash, fullName, birthDate, registeredAt,
                role, emailVerified, newGoogleSubject);
    }
}
