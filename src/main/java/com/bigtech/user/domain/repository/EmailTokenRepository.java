package com.bigtech.user.domain.repository;

import java.util.Optional;

import com.bigtech.user.domain.model.EmailToken;
import com.bigtech.user.domain.model.EmailTokenType;

public interface EmailTokenRepository {

    EmailToken save(EmailToken token);

    Optional<EmailToken> findByTokenHashAndType(String tokenHash, EmailTokenType type);

    void delete(String tokenHash);

    void deleteByUserIdAndType(Long userId, EmailTokenType type);
}
