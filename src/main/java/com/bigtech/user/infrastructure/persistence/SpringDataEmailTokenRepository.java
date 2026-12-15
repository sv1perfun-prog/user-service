package com.bigtech.user.infrastructure.persistence;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bigtech.user.domain.model.EmailTokenType;

interface SpringDataEmailTokenRepository extends JpaRepository<EmailTokenEntity, String> {

    Optional<EmailTokenEntity> findByTokenHashAndType(String tokenHash, EmailTokenType type);

    void deleteByUserIdAndType(Long userId, EmailTokenType type);
}
