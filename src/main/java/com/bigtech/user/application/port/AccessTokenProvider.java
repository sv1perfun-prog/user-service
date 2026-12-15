package com.bigtech.user.application.port;

import com.bigtech.user.application.dto.IssuedToken;
import java.util.Optional;

/** Issues access tokens and reads them back. */
public interface AccessTokenProvider {

    IssuedToken issue(final Long userId);

    /** Returns the user ID, or an empty result if the token is malformed, forged or expired. */
    Optional<Long> findUserId(final String token);
}
