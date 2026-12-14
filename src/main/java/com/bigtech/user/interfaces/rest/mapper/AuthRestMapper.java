package com.bigtech.user.interfaces.rest.mapper;

import com.bigtech.user.application.dto.IssuedToken;
import com.bigtech.user.application.dto.RegisterUserCommand;
import com.bigtech.user.interfaces.rest.dto.LoginResponse;
import com.bigtech.user.interfaces.rest.dto.RegisterRequest;
import com.bigtech.user.interfaces.rest.dto.TokenValidationResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AuthRestMapper {

    RegisterUserCommand toCommand(RegisterRequest request);

    @Mapping(target = "tokenType", constant = "Bearer")
    LoginResponse toLoginResponse(IssuedToken token);

    @Mapping(target = "userId", source = "userId")
    TokenValidationResponse toTokenValidationResponse(Long userId);
}
