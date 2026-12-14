package com.bigtech.user.infrastructure.persistence;

import com.bigtech.user.domain.model.User;
import com.bigtech.user.domain.repository.UserRepository;
import com.bigtech.user.infrastructure.persistence.mapper.UserPersistenceMapper;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** Adapter that maps the domain {@link UserRepository} port onto Spring Data JPA. */
@Repository
class JpaUserRepository implements UserRepository {

    private final SpringDataUserRepository jpa;
    private final UserPersistenceMapper mapper;

    JpaUserRepository(SpringDataUserRepository jpa, UserPersistenceMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public User save(User user) {
        return mapper.toDomain(jpa.save(mapper.toEntity(user)));
    }

    @Override
    public Optional<User> findById(Long id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpa.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpa.existsByEmail(email);
    }
}
