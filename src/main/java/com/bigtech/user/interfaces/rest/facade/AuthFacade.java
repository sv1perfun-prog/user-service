package com.bigtech.user.interfaces.rest.facade;

import org.springframework.stereotype.Component;

import com.bigtech.user.application.AuthService;
import com.bigtech.user.application.EmailVerificationService;
import com.bigtech.user.application.PasswordService;
import com.bigtech.user.application.dto.AuthenticatedUser;
import com.bigtech.user.interfaces.rest.dto.ChangePasswordRequest;
import com.bigtech.user.interfaces.rest.dto.EmailRequest;
import com.bigtech.user.interfaces.rest.dto.GoogleLoginRequest;
import com.bigtech.user.interfaces.rest.dto.LoginRequest;
import com.bigtech.user.interfaces.rest.dto.LoginResponse;
import com.bigtech.user.interfaces.rest.dto.RegisterRequest;
import com.bigtech.user.interfaces.rest.dto.ResetPasswordRequest;
import com.bigtech.user.interfaces.rest.dto.TokenRequest;
import com.bigtech.user.interfaces.rest.dto.TokenValidationResponse;
import com.bigtech.user.interfaces.rest.dto.UserResponse;
import com.bigtech.user.interfaces.rest.mapper.AuthRestMapper;
import com.bigtech.user.interfaces.rest.mapper.UserRestMapper;

/** Sits between the authentication endpoints and the services: calls services and maps their results. */
@Component
public class AuthFacade {

    private final AuthService authService;
    private final EmailVerificationService emailVerificationService;
    private final PasswordService passwordService;
    private final AuthRestMapper authMapper;
    private final UserRestMapper userMapper;

    public AuthFacade(final AuthService authService,
                      final EmailVerificationService emailVerificationService,
                      final PasswordService passwordService,
                      final AuthRestMapper authMapper,
                      final UserRestMapper userMapper) {
        this.authService = authService;
        this.emailVerificationService = emailVerificationService;
        this.passwordService = passwordService;
        this.authMapper = authMapper;
        this.userMapper = userMapper;
    }

    public UserResponse register(final RegisterRequest request) {
        return userMapper.toResponse(authService.register(authMapper.toCommand(request)));
    }

    public LoginResponse login(final LoginRequest request) {
        return authMapper.toLoginResponse(authService.login(request.email(), request.password()));
    }

    public LoginResponse loginWithGoogle(final GoogleLoginRequest request) {
        return authMapper.toLoginResponse(authService.loginWithGoogle(request.idToken()));
    }

    public TokenValidationResponse validate(final AuthenticatedUser user) {
        return authMapper.toTokenValidationResponse(user);
    }

    public void verifyEmail(final TokenRequest request) {
        emailVerificationService.verify(request.token());
    }

    public void resendVerification(final EmailRequest request) {
        emailVerificationService.resend(request.email());
    }

    public void forgotPassword(final EmailRequest request) {
        passwordService.requestReset(request.email());
    }

    public void resetPassword(final ResetPasswordRequest request) {
        passwordService.reset(request.token(), request.newPassword(), request.confirmPassword());
    }

    public void changePassword(final AuthenticatedUser user, final ChangePasswordRequest request) {
        passwordService.change(user.userId(),
                request.currentPassword(),
                request.newPassword(),
                request.confirmPassword());
    }
}
