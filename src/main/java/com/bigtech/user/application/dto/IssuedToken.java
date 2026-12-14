package com.bigtech.user.application.dto;

import java.time.Instant;

/** A newly issued access token. This is the only moment the raw token value is available. */
public record IssuedToken(String accessToken, Instant expiresAt) {
}
