package com.bigtech.user.infrastructure.persistence;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.bigtech.user.domain.model.EmailToken;
import com.bigtech.user.domain.model.EmailTokenType;
import com.bigtech.user.domain.repository.EmailTokenRepository;
import com.bigtech.user.infrastructure.persistence.mapper.EmailTokenPersistenceMapper;

/** Adapter that maps the domain {@link EmailTokenRepository} port onto Spring Data JPA. */
@Repository
class JpaEmailTokenRepository implements EmailTokenRepository {

    private final SpringDataEmailTokenRepository jpa;
    private final EmailTokenPersistenceMapper mapper;

    JpaEmailTokenRepository(final SpringDataEmailTokenRepository jpa, final EmailTokenPersistenceMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public EmailToken save(final EmailToken token) {
        return mapper.toDomain(jpa.save(mapper.toEntity(token)));
    }

    @Override
    public Optional<EmailToken> findByTokenHashAndType(final String tokenHash, final EmailTokenType type) {
        return jpa.findByTokenHashAndType(tokenHash, type).map(mapper::toDomain);
    }

    @Override
    public void delete(final String tokenHash) {
        jpa.deleteById(tokenHash);
    }

    @Override
    public void deleteByUserIdAndType(final Long userId, final EmailTokenType type) {
        jpa.deleteByUserIdAndType(userId, type);
    }
}
