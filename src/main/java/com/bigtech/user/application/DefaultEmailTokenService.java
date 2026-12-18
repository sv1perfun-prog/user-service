package com.bigtech.user.application;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

import com.bigtech.user.domain.exception.InvalidEmailTokenException;
import com.bigtech.user.domain.model.EmailToken;
import com.bigtech.user.domain.model.EmailTokenType;
import com.bigtech.user.domain.repository.EmailTokenRepository;

/**
 * Plain Java implementation of {@link EmailTokenService}. The database keeps only token hashes.
 * It is registered as a bean in infrastructure.
 */
public class DefaultEmailTokenService implements EmailTokenService {

    private static final String HASH_ALGORITHM = "SHA-256";
    private static final int TOKEN_BYTES = 32;

    private final EmailTokenRepository tokens;
    private final Duration verificationTtl;
    private final Duration resetTtl;
    private final SecureRandom random = new SecureRandom();

    public DefaultEmailTokenService(final EmailTokenRepository tokens,
                                    final Duration verificationTtl,
                                    final Duration resetTtl) {
        this.tokens = tokens;
        this.verificationTtl = verificationTtl;
        this.resetTtl = resetTtl;
    }

    @Override
    public String issue(final Long userId, final EmailTokenType type) {
        tokens.deleteByUserIdAndType(userId, type);
        final byte[] bytes = new byte[TOKEN_BYTES];
        random.nextBytes(bytes);
        final String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokens.save(new EmailToken(hash(rawToken), userId, type, Instant.now().plus(ttl(type))));
        return rawToken;
    }

    @Override
    public Long redeem(final String rawToken, final EmailTokenType type) {
        final EmailToken token = tokens.findByTokenHashAndType(hash(rawToken.trim()), type)
                .orElseThrow(InvalidEmailTokenException::new);
        tokens.delete(token.tokenHash());
        if (token.isExpired(Instant.now())) {
            throw new InvalidEmailTokenException();
        }
        return token.userId();
    }

    private Duration ttl(final EmailTokenType type) {
        return switch (type) {
            case EMAIL_VERIFICATION -> verificationTtl;
            case PASSWORD_RESET -> resetTtl;
        };
    }

    private static String hash(final String rawToken) {
        try {
            final byte[] digest = MessageDigest.getInstance(HASH_ALGORITHM)
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (final NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
