package com.bigtech.user.domain.repository;

import com.bigtech.user.domain.model.User;
import java.util.Optional;

public interface UserRepository {

    User save(final User user);

    Optional<User> findById(final Long id);

    Optional<User> findByEmail(final String email);

    boolean existsByEmail(final String email);
}
