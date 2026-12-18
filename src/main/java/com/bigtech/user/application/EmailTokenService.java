package com.bigtech.user.application;

import com.bigtech.user.domain.exception.InvalidEmailTokenException;
import com.bigtech.user.domain.model.EmailTokenType;

/** Creates and redeems single-use tokens for email links. */
public interface EmailTokenService {

    /** Replaces any earlier token of the same type for the user and returns the new raw value. */
    String issue(Long userId, EmailTokenType type);

    /**
     * Deletes the token and returns the user ID.
     *
     * @throws InvalidEmailTokenException if the token is unknown, used or expired
     */
    Long redeem(String rawToken, EmailTokenType type);
}
