package com.bigtech.user.application.dto;

/** The data of a verified Google ID token that the service uses. */
public record GoogleProfile(
        String subject,
        String email,
        boolean emailVerified,
        String name
) {
}
