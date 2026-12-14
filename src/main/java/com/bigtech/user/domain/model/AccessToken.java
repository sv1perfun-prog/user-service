package com.bigtech.user.domain.model;

import java.time.Instant;

/**
 * A stored access token. Only the SHA-256 hash of the raw token is persisted,
 * so a database leak does not expose usable tokens.
 */
public record AccessToken(String tokenHash, Long userId, Instant expiresAt) {
}
