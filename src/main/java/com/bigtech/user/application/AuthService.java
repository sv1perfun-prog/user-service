package com.bigtech.user.application;

import java.util.Optional;

import com.bigtech.user.application.dto.IssuedToken;
import com.bigtech.user.application.dto.RegisterUserCommand;
import com.bigtech.user.domain.exception.EmailAlreadyRegisteredException;
import com.bigtech.user.domain.exception.EmailNotVerifiedException;
import com.bigtech.user.domain.exception.InvalidCredentialsException;
import com.bigtech.user.domain.exception.InvalidGoogleTokenException;
import com.bigtech.user.domain.exception.PasswordMismatchException;
import com.bigtech.user.domain.model.User;

/** Registration and sign-in. */
public interface AuthService {

    /**
     * Creates an unconfirmed account and sends the confirmation link. The user cannot log in before
     * that.
     *
     * @throws PasswordMismatchException if the password and its confirmation differ
     * @throws EmailAlreadyRegisteredException if the email is taken
     */
    User register(RegisterUserCommand command);

    /**
     * Signs in with an email and a password.
     *
     * @throws InvalidCredentialsException if the email or the password is wrong
     * @throws EmailNotVerifiedException if the email is not confirmed yet
     */
    IssuedToken login(String email, String rawPassword);

    /**
     * Signs in with a Google ID token. A new account is created on the first sign-in. An existing
     * account with the same email is linked to Google.
     *
     * @throws InvalidGoogleTokenException if the token is not valid or its email is not verified
     */
    IssuedToken loginWithGoogle(String idToken);

    @ReadOnly
    Optional<User> findUser(Long userId);
}
