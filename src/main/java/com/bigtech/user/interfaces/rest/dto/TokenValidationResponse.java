package com.bigtech.user.interfaces.rest.dto;

import com.bigtech.user.domain.model.Role;

public record TokenValidationResponse(Long userId, Role role) {
}
