package com.bigtech.user.application;

import com.bigtech.user.domain.exception.EmailAlreadyRegisteredException;
import com.bigtech.user.domain.exception.InvalidCredentialsException;
import com.bigtech.user.domain.model.AccessToken;
import com.bigtech.user.domain.model.User;
import com.bigtech.user.domain.repository.AccessTokenRepository;
import com.bigtech.user.domain.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository users;
    private final AccessTokenRepository tokens;
    private final PasswordEncoder passwordEncoder;
    private final Duration tokenTtl;

    public AuthService(UserRepository users,
                       AccessTokenRepository tokens,
                       PasswordEncoder passwordEncoder,
                       @Value("${app.auth.token-ttl-hours}") long tokenTtlHours) {
        this.users = users;
        this.tokens = tokens;
        this.passwordEncoder = passwordEncoder;
        this.tokenTtl = Duration.ofHours(tokenTtlHours);
    }

    @Transactional
    public User register(String email, String rawPassword, String fullName, LocalDate birthDate) {
        String normalizedEmail = normalizeEmail(email);
        if (users.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyRegisteredException(normalizedEmail);
        }
        return users.save(new User(
                null,
                normalizedEmail,
                passwordEncoder.encode(rawPassword),
                fullName.trim(),
                birthDate,
                Instant.now()));
    }

    @Transactional
    public IssuedToken login(String email, String rawPassword) {
        User user = users.findByEmail(normalizeEmail(email))
                .filter(u -> passwordEncoder.matches(rawPassword, u.passwordHash()))
                .orElseThrow(InvalidCredentialsException::new);

        String rawToken = generateRawToken();
        Instant expiresAt = Instant.now().plus(tokenTtl);
        tokens.save(new AccessToken(sha256Hex(rawToken), user.id(), expiresAt));
        return new IssuedToken(rawToken, expiresAt);
    }

    @Transactional(readOnly = true)
    public Optional<Long> findUserIdByToken(String rawToken) {
        return tokens.findByTokenHash(sha256Hex(rawToken))
                .filter(token -> token.expiresAt().isAfter(Instant.now()))
                .map(AccessToken::userId);
    }

    @Transactional(readOnly = true)
    public Optional<User> findUser(Long userId) {
        return users.findById(userId);
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private static String generateRawToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String sha256Hex(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    public record IssuedToken(String accessToken, Instant expiresAt) {
    }
}
