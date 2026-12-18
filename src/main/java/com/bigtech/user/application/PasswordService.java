package com.bigtech.user.application;

import com.bigtech.user.domain.exception.InvalidEmailTokenException;
import com.bigtech.user.domain.exception.PasswordMismatchException;
import com.bigtech.user.domain.exception.WrongCurrentPasswordException;

/** Changing a known password and resetting a forgotten one by email. */
public interface PasswordService {

    /** Does nothing for unknown emails, so the caller cannot probe for accounts. */
    void requestReset(String email);

    /**
     * Sets a new password. The link came from the mailbox, so the email counts as confirmed.
     * The confirmation is checked first, so a typo does not use up the link.
     *
     * @throws PasswordMismatchException if the password and its confirmation differ
     * @throws InvalidEmailTokenException if the token is unknown, used or expired
     */
    void reset(String rawToken, String newPassword, String confirmPassword);

    /**
     * Accounts without a password (Google sign-in only) must use the reset link to set one.
     *
     * @throws WrongCurrentPasswordException if the current password is wrong or the account has none
     * @throws PasswordMismatchException if the new password and its confirmation differ
     */
    void change(Long userId, String currentPassword, String newPassword, String confirmPassword);
}
