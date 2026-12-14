package com.bigtech.user.interfaces.rest;

import com.bigtech.user.interfaces.rest.dto.LoginRequest;
import com.bigtech.user.interfaces.rest.dto.LoginResponse;
import com.bigtech.user.interfaces.rest.dto.RegisterRequest;
import com.bigtech.user.interfaces.rest.dto.TokenValidationResponse;
import com.bigtech.user.interfaces.rest.dto.UserResponse;
import com.bigtech.user.interfaces.rest.facade.AuthFacade;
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
@RequestMapping(ApiPaths.AUTH)
public class AuthController {

    private final AuthFacade authFacade;

    public AuthController(final AuthFacade authFacade) {
        this.authFacade = authFacade;
    }

    @PostMapping(ApiPaths.REGISTER)
    public ResponseEntity<UserResponse> register(@Valid @RequestBody final RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authFacade.register(request));
    }

    @PostMapping(ApiPaths.LOGIN)
    public LoginResponse login(@Valid @RequestBody final LoginRequest request) {
        return authFacade.login(request);
    }

    /** Called by other services to check a Bearer token. Returns 401 when the token is invalid. */
    @GetMapping(ApiPaths.VALIDATE)
    public TokenValidationResponse validate(@AuthenticationPrincipal final Long userId) {
        return authFacade.validate(userId);
    }
}
