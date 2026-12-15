package com.bigtech.user.interfaces.rest.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import com.bigtech.user.application.dto.IssuedToken;
import com.bigtech.user.application.dto.RegisterUserCommand;
import com.bigtech.user.interfaces.rest.dto.LoginResponse;
import com.bigtech.user.interfaces.rest.dto.RegisterRequest;
import com.bigtech.user.interfaces.rest.dto.TokenValidationResponse;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AuthRestMapper {

    String TOKEN_TYPE_FIELD = "tokenType";
    String TOKEN_TYPE = "Bearer";
    String USER_ID_FIELD = "userId";

    RegisterUserCommand toCommand(RegisterRequest request);

    @Mapping(target = TOKEN_TYPE_FIELD, constant = TOKEN_TYPE)
    LoginResponse toLoginResponse(IssuedToken token);

    @Mapping(target = USER_ID_FIELD, source = USER_ID_FIELD)
    TokenValidationResponse toTokenValidationResponse(Long userId);
}
