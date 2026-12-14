package com.bigtech.user.infrastructure.persistence;

import com.bigtech.user.domain.model.User;
import com.bigtech.user.domain.repository.UserRepository;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** Adapter that maps the domain {@link UserRepository} port onto Spring Data JPA. */
@Repository
class JpaUserRepository implements UserRepository {

    private final SpringDataUserRepository jpa;

    JpaUserRepository(SpringDataUserRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public User save(User user) {
        // Only inserts are supported at this stage: the domain never updates users yet.
        UserEntity entity = new UserEntity();
        entity.setEmail(user.email());
        entity.setPasswordHash(user.passwordHash());
        entity.setFullName(user.fullName());
        entity.setBirthDate(user.birthDate());
        entity.setRegisteredAt(user.registeredAt());
        return toDomain(jpa.save(entity));
    }

    @Override
    public Optional<User> findById(Long id) {
        return jpa.findById(id).map(JpaUserRepository::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpa.findByEmail(email).map(JpaUserRepository::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpa.existsByEmail(email);
    }

    private static User toDomain(UserEntity e) {
        return new User(e.getId(), e.getEmail(), e.getPasswordHash(), e.getFullName(),
                e.getBirthDate(), e.getRegisteredAt());
    }
}
