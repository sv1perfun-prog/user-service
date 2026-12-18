package com.bigtech.user.application;

import java.time.Instant;
import java.util.Optional;

import com.bigtech.user.application.dto.GoogleProfile;
import com.bigtech.user.application.dto.IssuedToken;
import com.bigtech.user.application.dto.RegisterUserCommand;
import com.bigtech.user.application.port.AccessTokenProvider;
import com.bigtech.user.application.port.GoogleIdentityVerifier;
import com.bigtech.user.application.port.PasswordHasher;
import com.bigtech.user.domain.exception.EmailAlreadyRegisteredException;
import com.bigtech.user.domain.exception.EmailNotVerifiedException;
import com.bigtech.user.domain.exception.InvalidCredentialsException;
import com.bigtech.user.domain.exception.InvalidGoogleTokenException;
import com.bigtech.user.domain.exception.PasswordMismatchException;
import com.bigtech.user.domain.model.Role;
import com.bigtech.user.domain.model.User;
import com.bigtech.user.domain.repository.UserRepository;

/** Plain Java implementation of {@link AuthService}. It is registered as a bean in infrastructure. */
public class DefaultAuthService implements AuthService {

    private static final String GOOGLE_EMAIL_NOT_VERIFIED = "Google email is not verified";

    private final UserRepository users;
    private final AccessTokenProvider tokens;
    private final PasswordHasher passwordHasher;
    private final AdminPolicy adminPolicy;
    private final EmailVerificationService emailVerification;
    private final GoogleIdentityVerifier googleVerifier;

    public DefaultAuthService(final UserRepository users,
                              final AccessTokenProvider tokens,
                              final PasswordHasher passwordHasher,
                              final AdminPolicy adminPolicy,
                              final EmailVerificationService emailVerification,
                              final GoogleIdentityVerifier googleVerifier) {
        this.users = users;
        this.tokens = tokens;
        this.passwordHasher = passwordHasher;
        this.adminPolicy = adminPolicy;
        this.emailVerification = emailVerification;
        this.googleVerifier = googleVerifier;
    }

    @Override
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
                passwordHasher.hash(command.password()),
                command.fullName().trim(),
                command.birthDate(),
                Instant.now(),
                adminPolicy.roleFor(normalizedEmail),
                false,
                null));
        emailVerification.sendVerification(user);
        return user;
    }

    @Override
    public IssuedToken login(final String email, final String rawPassword) {
        final User user = users.findByEmail(Emails.normalize(email))
                .filter(u -> u.passwordHash() != null && passwordHasher.matches(rawPassword, u.passwordHash()))
                .orElseThrow(InvalidCredentialsException::new);
        if (!user.emailVerified()) {
            throw new EmailNotVerifiedException();
        }
        return issueToken(user);
    }

    @Override
    public IssuedToken loginWithGoogle(final String idToken) {
        final GoogleProfile profile = googleVerifier.verify(idToken);
        if (!profile.emailVerified()) {
            throw new InvalidGoogleTokenException(GOOGLE_EMAIL_NOT_VERIFIED);
        }
        final User user = users.findByGoogleSubject(profile.subject())
                .orElseGet(() -> linkOrCreate(profile));
        return issueToken(user);
    }

    @Override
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
