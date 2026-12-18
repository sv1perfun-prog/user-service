package com.bigtech.user.interfaces.rest.dto;

import jakarta.validation.constraints.NotBlank;

/** The token from the link in an email. */
public record TokenRequest(@NotBlank String token) {
}
