package com.bigtech.user.application;

import com.bigtech.user.application.port.EmailNotifier;
import com.bigtech.user.domain.exception.InvalidEmailTokenException;
import com.bigtech.user.domain.model.EmailTokenType;
import com.bigtech.user.domain.model.User;
import com.bigtech.user.domain.repository.UserRepository;

/**
 * Plain Java implementation of {@link EmailVerificationService}. It is registered as a bean in
 * infrastructure.
 */
public class DefaultEmailVerificationService implements EmailVerificationService {

    private final UserRepository users;
    private final EmailTokenService emailTokens;
    private final EmailNotifier notifier;

    public DefaultEmailVerificationService(final UserRepository users,
                                           final EmailTokenService emailTokens,
                                           final EmailNotifier notifier) {
        this.users = users;
        this.emailTokens = emailTokens;
        this.notifier = notifier;
    }

    @Override
    public void sendVerification(final User user) {
        final String token = emailTokens.issue(user.id(), EmailTokenType.EMAIL_VERIFICATION);
        notifier.sendEmailVerification(user.email(), user.fullName(), token);
    }

    @Override
    public void verify(final String rawToken) {
        final Long userId = emailTokens.redeem(rawToken, EmailTokenType.EMAIL_VERIFICATION);
        final User user = users.findById(userId).orElseThrow(InvalidEmailTokenException::new);
        if (!user.emailVerified()) {
            users.save(user.copyAsVerified());
        }
    }

    @Override
    public void resend(final String email) {
        users.findByEmail(Emails.normalize(email))
                .filter(user -> !user.emailVerified())
                .ifPresent(this::sendVerification);
    }
}
