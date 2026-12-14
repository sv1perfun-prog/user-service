package com.bigtech.user.application;

import com.bigtech.user.application.dto.IssuedToken;
import com.bigtech.user.application.dto.RegisterUserCommand;
import com.bigtech.user.application.port.AccessTokenProvider;
import com.bigtech.user.domain.exception.EmailAlreadyRegisteredException;
import com.bigtech.user.domain.exception.InvalidCredentialsException;
import com.bigtech.user.domain.model.User;
import com.bigtech.user.domain.repository.UserRepository;
import java.time.Instant;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository users;
    private final AccessTokenProvider tokens;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository users, AccessTokenProvider tokens, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.tokens = tokens;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegisterUserCommand command) {
        String normalizedEmail = normalizeEmail(command.email());
        if (users.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyRegisteredException(normalizedEmail);
        }
        return users.save(new User(
                null,
                normalizedEmail,
                passwordEncoder.encode(command.password()),
                command.fullName().trim(),
                command.birthDate(),
                Instant.now()));
    }

    @Transactional(readOnly = true)
    public IssuedToken login(String email, String rawPassword) {
        User user = users.findByEmail(normalizeEmail(email))
                .filter(u -> passwordEncoder.matches(rawPassword, u.passwordHash()))
                .orElseThrow(InvalidCredentialsException::new);
        return tokens.issue(user.id());
    }

    public Optional<Long> findUserIdByToken(String token) {
        return tokens.findUserId(token);
    }

    @Transactional(readOnly = true)
    public Optional<User> findUser(Long userId) {
        return users.findById(userId);
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
