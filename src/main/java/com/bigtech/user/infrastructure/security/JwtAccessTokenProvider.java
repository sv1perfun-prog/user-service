package com.bigtech.user.infrastructure.security;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import com.bigtech.user.application.dto.IssuedToken;
import com.bigtech.user.application.port.AccessTokenProvider;

/** Stateless access tokens: JWTs signed with HMAC-SHA256. Nothing is stored in the database. */
@Component
class JwtAccessTokenProvider implements AccessTokenProvider {

    private static final String ISSUER = "user-service";
    private static final String SECRET_PROPERTY = "${app.auth.jwt-secret}";
    private static final String TOKEN_TTL_PROPERTY = "${app.auth.token-ttl-hours}";
    private static final String KEY_ALGORITHM = "HmacSHA256";
    private static final String SHORT_SECRET_MESSAGE = "app.auth.jwt-secret must be at least %d bytes";
    private static final int MIN_SECRET_BYTES = 32;

    private final JwtEncoder encoder;
    private final NimbusJwtDecoder decoder;
    private final Duration tokenTtl;

    JwtAccessTokenProvider(@Value(SECRET_PROPERTY) final String base64Secret,
                           @Value(TOKEN_TTL_PROPERTY) final long tokenTtlHours) {
        final SecretKey key = toKey(base64Secret);
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        this.decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        this.decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));
        this.tokenTtl = Duration.ofHours(tokenTtlHours);
    }

    @Override
    public IssuedToken issue(final Long userId) {
        // JWT timestamps have second precision.
        final Instant issuedAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        final Instant expiresAt = issuedAt.plus(tokenTtl);
        final JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(userId.toString())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .build();
        final JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        final String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new IssuedToken(token, expiresAt);
    }

    @Override
    public Optional<Long> findUserId(final String token) {
        try {
            return Optional.of(Long.valueOf(decoder.decode(token).getSubject()));
        } catch (final JwtException e) {
            return Optional.empty();
        }
    }

    private static SecretKey toKey(final String base64Secret) {
        final byte[] bytes = Base64.getDecoder().decode(base64Secret.trim());
        if (bytes.length < MIN_SECRET_BYTES) {
            throw new IllegalStateException(SHORT_SECRET_MESSAGE.formatted(MIN_SECRET_BYTES));
        }
        return new SecretKeySpec(bytes, KEY_ALGORITHM);
    }
}
