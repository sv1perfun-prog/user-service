package com.bigtech.user.application;

import com.bigtech.user.domain.exception.InvalidEmailTokenException;
import com.bigtech.user.domain.model.User;

/** Confirms email addresses with a link sent to the mailbox. */
public interface EmailVerificationService {

    void sendVerification(User user);

    /**
     * Confirms the email that the token was sent to.
     *
     * @throws InvalidEmailTokenException if the token is unknown, used or expired
     */
    void verify(String rawToken);

    /** Does nothing for unknown or already confirmed emails, so the caller cannot probe for accounts. */
    void resend(String email);
}
