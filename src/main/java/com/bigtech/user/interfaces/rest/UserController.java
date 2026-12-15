package com.bigtech.user.interfaces.rest;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bigtech.user.application.dto.AuthenticatedUser;
import com.bigtech.user.interfaces.rest.dto.UserResponse;
import com.bigtech.user.interfaces.rest.facade.UserFacade;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserFacade userFacade;

    public UserController(final UserFacade userFacade) {
        this.userFacade = userFacade;
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal final AuthenticatedUser user) {
        return userFacade.getUser(user.userId());
    }
}
