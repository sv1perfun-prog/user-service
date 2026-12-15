package com.bigtech.user.interfaces.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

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
import com.bigtech.user.interfaces.rest.facade.AuthFacade;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthFacade authFacade;

    public AuthController(final AuthFacade authFacade) {
        this.authFacade = authFacade;
    }

    /** Creates an unconfirmed account and sends the confirmation email. */
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody final RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authFacade.register(request));
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody final LoginRequest request) {
        return authFacade.login(request);
    }

    @PostMapping("/google")
    public LoginResponse google(@Valid @RequestBody final GoogleLoginRequest request) {
        return authFacade.loginWithGoogle(request);
    }

    @PostMapping("/verify-email")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void verifyEmail(@Valid @RequestBody final TokenRequest request) {
        authFacade.verifyEmail(request);
    }

    /** Always answers 202, whether or not the email has an unconfirmed account. */
    @PostMapping("/resend-verification")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void resendVerification(@Valid @RequestBody final EmailRequest request) {
        authFacade.resendVerification(request);
    }

    /** Always answers 202, whether or not the email has an account. */
    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void forgotPassword(@Valid @RequestBody final EmailRequest request) {
        authFacade.forgotPassword(request);
    }

    @PostMapping("/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@Valid @RequestBody final ResetPasswordRequest request) {
        authFacade.resetPassword(request);
    }

    @PostMapping("/change-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal final AuthenticatedUser user,
                               @Valid @RequestBody final ChangePasswordRequest request) {
        authFacade.changePassword(user, request);
    }

    /** Called by other services to check a Bearer token. Returns 401 when the token is invalid. */
    @GetMapping("/validate")
    public TokenValidationResponse validate(@AuthenticationPrincipal final AuthenticatedUser user) {
        return authFacade.validate(user);
    }
}
