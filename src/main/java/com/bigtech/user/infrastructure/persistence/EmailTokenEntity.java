package com.bigtech.user.infrastructure.persistence;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.bigtech.user.domain.model.EmailTokenType;

@Entity
@Table(name = "email_tokens")
@Getter
@Setter
@NoArgsConstructor
public class EmailTokenEntity {

    private static final String TOKEN_HASH_COLUMN = "token_hash";
    private static final String USER_ID_COLUMN = "user_id";
    private static final String EXPIRES_AT_COLUMN = "expires_at";
    private static final int HASH_LENGTH = 64;
    private static final int TYPE_LENGTH = 30;

    @Id
    @Column(name = TOKEN_HASH_COLUMN, length = HASH_LENGTH)
    private String tokenHash;

    @Column(name = USER_ID_COLUMN, nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = TYPE_LENGTH)
    private EmailTokenType type;

    @Column(name = EXPIRES_AT_COLUMN, nullable = false)
    private Instant expiresAt;
}
