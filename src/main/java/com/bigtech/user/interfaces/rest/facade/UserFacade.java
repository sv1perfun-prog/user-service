package com.bigtech.user.interfaces.rest.facade;

import org.springframework.stereotype.Component;

import com.bigtech.user.application.AuthService;
import com.bigtech.user.domain.exception.UserNotFoundException;
import com.bigtech.user.interfaces.rest.dto.UserResponse;
import com.bigtech.user.interfaces.rest.mapper.UserRestMapper;

/** Sits between the user endpoints and the services: calls services and maps their results. */
@Component
public class UserFacade {

    private final AuthService authService;
    private final UserRestMapper userMapper;

    public UserFacade(final AuthService authService, final UserRestMapper userMapper) {
        this.authService = authService;
        this.userMapper = userMapper;
    }

    public UserResponse getUser(final Long userId) {
        return authService.findUser(userId)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }
}
