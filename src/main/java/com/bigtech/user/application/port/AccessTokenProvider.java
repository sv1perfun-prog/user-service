package com.bigtech.user.application.port;

import java.util.Optional;

import com.bigtech.user.application.dto.IssuedToken;

/** Issues access tokens and reads them back. */
public interface AccessTokenProvider {

    IssuedToken issue(Long userId);

    /** Returns the user ID, or an empty result if the token is malformed, forged or expired. */
    Optional<Long> findUserId(String token);
}
