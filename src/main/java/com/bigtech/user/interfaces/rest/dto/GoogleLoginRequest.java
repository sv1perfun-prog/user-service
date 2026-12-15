package com.bigtech.user.interfaces.rest.dto;

import jakarta.validation.constraints.NotBlank;

/** The ID token (credential) that Google Identity Services gives the frontend. */
public record GoogleLoginRequest(@NotBlank String idToken) {
}
