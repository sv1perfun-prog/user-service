package com.bigtech.user.application.dto;

import com.bigtech.user.domain.model.Role;

/** The owner of a valid access token. */
public record AuthenticatedUser(Long userId, Role role) {
}
