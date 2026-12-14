package com.bigtech.user.domain.repository;

import com.bigtech.user.domain.model.AccessToken;
import java.util.Optional;

public interface AccessTokenRepository {

    void save(AccessToken token);

    Optional<AccessToken> findByTokenHash(String tokenHash);
}
