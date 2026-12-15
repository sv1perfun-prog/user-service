package com.bigtech.user.application;

import java.time.Instant;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bigtech.user.application.dto.AuthenticatedUser;
import com.bigtech.user.application.dto.GoogleProfile;
import com.bigtech.user.application.dto.IssuedToken;
import com.bigtech.user.application.dto.RegisterUserCommand;
import com.bigtech.user.application.port.AccessTokenProvider;
import com.bigtech.user.application.port.GoogleIdentityVerifier;
import com.bigtech.user.domain.exception.EmailAlreadyRegisteredException;
import com.bigtech.user.domain.exception.EmailNotVerifiedException;
import com.bigtech.user.domain.exception.InvalidCredentialsException;
import com.bigtech.user.domain.exception.InvalidGoogleTokenException;
import com.bigtech.user.domain.exception.PasswordMismatchException;
import com.bigtech.user.domain.model.Role;
import com.bigtech.user.domain.model.User;
import com.bigtech.user.domain.repository.UserRepository;

@Service
public class AuthService {

    private static final String GOOGLE_EMAIL_NOT_VERIFIED = "Google email is not verified";

    private final UserRepository users;
    private final AccessTokenProvider tokens;
    private final PasswordEncoder passwordEncoder;
    private final AdminPolicy adminPolicy;
    private final EmailVerificationService emailVerification;
    private final GoogleIdentityVerifier googleVerifier;

    public AuthService(final UserRepository users,
                       final AccessTokenProvider tokens,
                       final PasswordEncoder passwordEncoder,
                       final AdminPolicy adminPolicy,
                       final EmailVerificationService emailVerification,
                       final GoogleIdentityVerifier googleVerifier) {
        this.users = users;
        this.tokens = tokens;
        this.passwordEncoder = passwordEncoder;
        this.adminPolicy = adminPolicy;
        this.emailVerification = emailVerification;
        this.googleVerifier = googleVerifier;
    }

    /** Creates an unconfirmed account and sends the confirmation link. The user cannot log in before that. */
    @Transactional
    public User register(final RegisterUserCommand command) {
        if (!command.password().equals(command.confirmPassword())) {
            throw new PasswordMismatchException();
        }
        final String normalizedEmail = Emails.normalize(command.email());
        if (users.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyRegisteredException(normalizedEmail);
        }
        final User user = users.save(new User(
                null,
                normalizedEmail,
                passwordEncoder.encode(command.password()),
                command.fullName().trim(),
                command.birthDate(),
                Instant.now(),
                adminPolicy.roleFor(normalizedEmail),
                false,
                null));
        emailVerification.sendVerification(user);
        return user;
    }

    @Transactional
    public IssuedToken login(final String email, final String rawPassword) {
        final User user = users.findByEmail(Emails.normalize(email))
                .filter(u -> u.passwordHash() != null && passwordEncoder.matches(rawPassword, u.passwordHash()))
                .orElseThrow(InvalidCredentialsException::new);
        if (!user.emailVerified()) {
            throw new EmailNotVerifiedException();
        }
        return issueToken(user);
    }

    /**
     * Signs in with a Google ID token. A new account is created on the first sign-in. An existing
     * account with the same email is linked to Google.
     */
    @Transactional
    public IssuedToken loginWithGoogle(final String idToken) {
        final GoogleProfile profile = googleVerifier.verify(idToken);
        if (!profile.emailVerified()) {
            throw new InvalidGoogleTokenException(GOOGLE_EMAIL_NOT_VERIFIED);
        }
        final User user = users.findByGoogleSubject(profile.subject())
                .orElseGet(() -> linkOrCreate(profile));
        return issueToken(user);
    }

    public Optional<AuthenticatedUser> findAuthenticatedUser(final String token) {
        return tokens.parse(token);
    }

    @Transactional(readOnly = true)
    public Optional<User> findUser(final Long userId) {
        return users.findById(userId);
    }

    private User linkOrCreate(final GoogleProfile profile) {
        final String email = Emails.normalize(profile.email());
        return users.findByEmail(email)
                .map(existing -> users.save(linkToGoogle(existing, profile.subject())))
                .orElseGet(() -> users.save(new User(
                        null,
                        email,
                        null,
                        profile.name() == null || profile.name().isBlank() ? email : profile.name().trim(),
                        null,
                        Instant.now(),
                        adminPolicy.roleFor(email),
                        true,
                        profile.subject())));
    }

    /**
     * An account that was never confirmed may have been created by someone else, so its password
     * is dropped. The real owner can set a new one with the reset link.
     */
    private static User linkToGoogle(final User existing, final String googleSubject) {
        final User linked = existing.copyWithGoogleSubject(googleSubject).copyAsVerified();
        return existing.emailVerified() ? linked : linked.copyWithPasswordHash(null);
    }

    private IssuedToken issueToken(final User user) {
        final User current = promoteAdmin(user);
        return tokens.issue(current.id(), current.role());
    }

    /** Administrator emails are promoted on login, so the list can change after an account exists. */
    private User promoteAdmin(final User user) {
        if (adminPolicy.roleFor(user.email()) == Role.ADMIN && user.role() != Role.ADMIN) {
            return users.save(user.copyWithRole(Role.ADMIN));
        }
        return user;
    }
}
