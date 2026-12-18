package com.bigtech.user.application;

import com.bigtech.user.application.port.EmailNotifier;
import com.bigtech.user.application.port.PasswordHasher;
import com.bigtech.user.domain.exception.InvalidEmailTokenException;
import com.bigtech.user.domain.exception.PasswordMismatchException;
import com.bigtech.user.domain.exception.UserNotFoundException;
import com.bigtech.user.domain.exception.WrongCurrentPasswordException;
import com.bigtech.user.domain.model.EmailTokenType;
import com.bigtech.user.domain.model.User;
import com.bigtech.user.domain.repository.UserRepository;

/** Plain Java implementation of {@link PasswordService}. It is registered as a bean in infrastructure. */
public class DefaultPasswordService implements PasswordService {

    private final UserRepository users;
    private final EmailTokenService emailTokens;
    private final EmailNotifier notifier;
    private final PasswordHasher passwordHasher;

    public DefaultPasswordService(final UserRepository users,
                                  final EmailTokenService emailTokens,
                                  final EmailNotifier notifier,
                                  final PasswordHasher passwordHasher) {
        this.users = users;
        this.emailTokens = emailTokens;
        this.notifier = notifier;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public void requestReset(final String email) {
        users.findByEmail(Emails.normalize(email)).ifPresent(user -> {
            final String token = emailTokens.issue(user.id(), EmailTokenType.PASSWORD_RESET);
            notifier.sendPasswordReset(user.email(), user.fullName(), token);
        });
    }

    @Override
    public void reset(final String rawToken, final String newPassword, final String confirmPassword) {
        requireMatch(newPassword, confirmPassword);
        final Long userId = emailTokens.redeem(rawToken, EmailTokenType.PASSWORD_RESET);
        final User user = users.findById(userId).orElseThrow(InvalidEmailTokenException::new);
        users.save(user.copyWithPasswordHash(passwordHasher.hash(newPassword)).copyAsVerified());
    }

    @Override
    public void change(final Long userId,
                       final String currentPassword,
                       final String newPassword,
                       final String confirmPassword) {
        final User user = users.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        if (user.passwordHash() == null || !passwordHasher.matches(currentPassword, user.passwordHash())) {
            throw new WrongCurrentPasswordException();
        }
        requireMatch(newPassword, confirmPassword);
        users.save(user.copyWithPasswordHash(passwordHasher.hash(newPassword)));
    }

    private static void requireMatch(final String password, final String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            throw new PasswordMismatchException();
        }
    }
}
