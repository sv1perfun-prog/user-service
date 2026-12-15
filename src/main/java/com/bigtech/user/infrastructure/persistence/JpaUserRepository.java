package com.bigtech.user.infrastructure.persistence;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.bigtech.user.domain.model.User;
import com.bigtech.user.domain.repository.UserRepository;
import com.bigtech.user.infrastructure.persistence.mapper.UserPersistenceMapper;

/** Adapter that maps the domain {@link UserRepository} port onto Spring Data JPA. */
@Repository
class JpaUserRepository implements UserRepository {

    private final SpringDataUserRepository jpa;
    private final UserPersistenceMapper mapper;

    JpaUserRepository(final SpringDataUserRepository jpa, final UserPersistenceMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public User save(final User user) {
        return mapper.toDomain(jpa.save(mapper.toEntity(user)));
    }

    @Override
    public Optional<User> findById(final Long id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(final String email) {
        return jpa.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByGoogleSubject(final String googleSubject) {
        return jpa.findByGoogleSubject(googleSubject).map(mapper::toDomain);
    }

    @Override
    public boolean existsByEmail(final String email) {
        return jpa.existsByEmail(email);
    }
}
