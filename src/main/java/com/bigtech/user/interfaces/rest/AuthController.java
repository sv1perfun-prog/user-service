package com.bigtech.user.interfaces.rest;

import com.bigtech.user.application.AuthService;
import com.bigtech.user.domain.model.User;
import com.bigtech.user.interfaces.rest.dto.LoginRequest;
import com.bigtech.user.interfaces.rest.dto.LoginResponse;
import com.bigtech.user.interfaces.rest.dto.RegisterRequest;
import com.bigtech.user.interfaces.rest.dto.TokenValidationResponse;
import com.bigtech.user.interfaces.rest.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        User user = authService.register(request.email(), request.password(), request.fullName(), request.birthDate());
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.from(user));
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        AuthService.IssuedToken token = authService.login(request.email(), request.password());
        return new LoginResponse(token.accessToken(), "Bearer", token.expiresAt());
    }

    /** Called by other services to check a Bearer token. Returns 401 when the token is invalid. */
    @GetMapping("/validate")
    public TokenValidationResponse validate(@AuthenticationPrincipal Long userId) {
        return new TokenValidationResponse(userId);
    }
}
