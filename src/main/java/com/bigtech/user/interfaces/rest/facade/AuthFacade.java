package com.bigtech.user.interfaces.rest.facade;

import org.springframework.stereotype.Component;

import com.bigtech.user.application.AuthService;
import com.bigtech.user.interfaces.rest.dto.LoginRequest;
import com.bigtech.user.interfaces.rest.dto.LoginResponse;
import com.bigtech.user.interfaces.rest.dto.RegisterRequest;
import com.bigtech.user.interfaces.rest.dto.TokenValidationResponse;
import com.bigtech.user.interfaces.rest.dto.UserResponse;
import com.bigtech.user.interfaces.rest.mapper.AuthRestMapper;
import com.bigtech.user.interfaces.rest.mapper.UserRestMapper;

/** Sits between the authentication endpoints and the services: calls services and maps their results. */
@Component
public class AuthFacade {

    private final AuthService authService;
    private final AuthRestMapper authMapper;
    private final UserRestMapper userMapper;

    public AuthFacade(final AuthService authService,
                      final AuthRestMapper authMapper,
                      final UserRestMapper userMapper) {
        this.authService = authService;
        this.authMapper = authMapper;
        this.userMapper = userMapper;
    }

    public UserResponse register(final RegisterRequest request) {
        return userMapper.toResponse(authService.register(authMapper.toCommand(request)));
    }

    public LoginResponse login(final LoginRequest request) {
        return authMapper.toLoginResponse(authService.login(request.email(), request.password()));
    }

    public TokenValidationResponse validate(final Long userId) {
        return authMapper.toTokenValidationResponse(userId);
    }
}
