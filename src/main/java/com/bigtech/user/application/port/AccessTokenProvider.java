package com.bigtech.user.application.port;

import java.util.Optional;

import com.bigtech.user.application.dto.AuthenticatedUser;
import com.bigtech.user.application.dto.IssuedToken;
import com.bigtech.user.domain.model.Role;

/** Issues access tokens and reads them back. */
public interface AccessTokenProvider {

    IssuedToken issue(Long userId, Role role);

    /** Returns the token owner, or an empty result if the token is malformed, forged or expired. */
    Optional<AuthenticatedUser> parse(String token);
}
