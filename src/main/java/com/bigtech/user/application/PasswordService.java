package com.bigtech.user.application;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bigtech.user.application.port.EmailNotifier;
import com.bigtech.user.domain.exception.InvalidEmailTokenException;
import com.bigtech.user.domain.exception.PasswordMismatchException;
import com.bigtech.user.domain.exception.UserNotFoundException;
import com.bigtech.user.domain.exception.WrongCurrentPasswordException;
import com.bigtech.user.domain.model.EmailTokenType;
import com.bigtech.user.domain.model.User;
import com.bigtech.user.domain.repository.UserRepository;

/** Changing a known password and resetting a forgotten one by email. */
@Service
public class PasswordService {

    private final UserRepository users;
    private final EmailTokenService emailTokens;
    private final EmailNotifier notifier;
    private final PasswordEncoder passwordEncoder;

    public PasswordService(final UserRepository users,
                           final EmailTokenService emailTokens,
                           final EmailNotifier notifier,
                           final PasswordEncoder passwordEncoder) {
        this.users = users;
        this.emailTokens = emailTokens;
        this.notifier = notifier;
        this.passwordEncoder = passwordEncoder;
    }

    /** Does nothing for unknown emails, so the caller cannot probe for accounts. */
    @Transactional
    public void requestReset(final String email) {
        users.findByEmail(Emails.normalize(email)).ifPresent(user -> {
            final String token = emailTokens.issue(user.id(), EmailTokenType.PASSWORD_RESET);
            notifier.sendPasswordReset(user.email(), user.fullName(), token);
        });
    }

    /**
     * Sets a new password. The link came from the mailbox, so the email counts as confirmed.
     * The confirmation is checked first, so a typo does not use up the link.
     */
    @Transactional
    public void reset(final String rawToken, final String newPassword, final String confirmPassword) {
        requireMatch(newPassword, confirmPassword);
        final Long userId = emailTokens.redeem(rawToken, EmailTokenType.PASSWORD_RESET);
        final User user = users.findById(userId).orElseThrow(InvalidEmailTokenException::new);
        users.save(user.copyWithPasswordHash(passwordEncoder.encode(newPassword)).copyAsVerified());
    }

    /** Accounts without a password (Google sign-in only) must use the reset link to set one. */
    @Transactional
    public void change(final Long userId,
                       final String currentPassword,
                       final String newPassword,
                       final String confirmPassword) {
        final User user = users.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        if (user.passwordHash() == null || !passwordEncoder.matches(currentPassword, user.passwordHash())) {
            throw new WrongCurrentPasswordException();
        }
        requireMatch(newPassword, confirmPassword);
        users.save(user.copyWithPasswordHash(passwordEncoder.encode(newPassword)));
    }

    private static void requireMatch(final String password, final String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            throw new PasswordMismatchException();
        }
    }
}
