package com.bigtech.user.domain.model;

import java.time.Instant;

/** A single-use token sent by email. Only the hash of the token value is stored. */
public record EmailToken(
        String tokenHash,
        Long userId,
        EmailTokenType type,
        Instant expiresAt
) {

    public boolean isExpired(final Instant now) {
        return !expiresAt.isAfter(now);
    }
}
