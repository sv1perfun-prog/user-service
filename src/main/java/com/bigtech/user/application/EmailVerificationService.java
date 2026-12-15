package com.bigtech.user.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bigtech.user.application.port.EmailNotifier;
import com.bigtech.user.domain.exception.InvalidEmailTokenException;
import com.bigtech.user.domain.model.EmailTokenType;
import com.bigtech.user.domain.model.User;
import com.bigtech.user.domain.repository.UserRepository;

/** Confirms email addresses with a link sent to the mailbox. */
@Service
public class EmailVerificationService {

    private final UserRepository users;
    private final EmailTokenService emailTokens;
    private final EmailNotifier notifier;

    public EmailVerificationService(final UserRepository users,
                                    final EmailTokenService emailTokens,
                                    final EmailNotifier notifier) {
        this.users = users;
        this.emailTokens = emailTokens;
        this.notifier = notifier;
    }

    @Transactional
    public void sendVerification(final User user) {
        final String token = emailTokens.issue(user.id(), EmailTokenType.EMAIL_VERIFICATION);
        notifier.sendEmailVerification(user.email(), user.fullName(), token);
    }

    @Transactional
    public void verify(final String rawToken) {
        final Long userId = emailTokens.redeem(rawToken, EmailTokenType.EMAIL_VERIFICATION);
        final User user = users.findById(userId).orElseThrow(InvalidEmailTokenException::new);
        if (!user.emailVerified()) {
            users.save(user.copyAsVerified());
        }
    }

    /** Does nothing for unknown or already confirmed emails, so the caller cannot probe for accounts. */
    @Transactional
    public void resend(final String email) {
        users.findByEmail(Emails.normalize(email))
                .filter(user -> !user.emailVerified())
                .ifPresent(this::sendVerification);
    }
}
