package com.bigtech.user.infrastructure.persistence;

import com.bigtech.user.domain.model.AccessToken;
import com.bigtech.user.domain.repository.AccessTokenRepository;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** Adapter that maps the domain {@link AccessTokenRepository} port onto Spring Data JPA. */
@Repository
class JpaAccessTokenRepository implements AccessTokenRepository {

    private final SpringDataAccessTokenRepository jpa;

    JpaAccessTokenRepository(SpringDataAccessTokenRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void save(AccessToken token) {
        AccessTokenEntity entity = new AccessTokenEntity();
        entity.setTokenHash(token.tokenHash());
        entity.setUserId(token.userId());
        entity.setExpiresAt(token.expiresAt());
        jpa.save(entity);
    }

    @Override
    public Optional<AccessToken> findByTokenHash(String tokenHash) {
        return jpa.findById(tokenHash)
                .map(e -> new AccessToken(e.getTokenHash(), e.getUserId(), e.getExpiresAt()));
    }
}
