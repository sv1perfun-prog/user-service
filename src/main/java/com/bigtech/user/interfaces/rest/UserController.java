package com.bigtech.user.interfaces.rest;

import com.bigtech.user.interfaces.rest.dto.UserResponse;
import com.bigtech.user.interfaces.rest.facade.UserFacade;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.USERS)
public class UserController {

    private final UserFacade userFacade;

    public UserController(final UserFacade userFacade) {
        this.userFacade = userFacade;
    }

    @GetMapping(ApiPaths.CURRENT_USER)
    public UserResponse me(@AuthenticationPrincipal final Long userId) {
        return userFacade.getUser(userId);
    }
}
