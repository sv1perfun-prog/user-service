package com.bigtech.user.domain.repository;

import java.util.Optional;

import com.bigtech.user.domain.model.User;

public interface UserRepository {

    User save(User user);

    Optional<User> findById(Long id);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
