package com.bigtech.user.interfaces.rest.mapper;

import com.bigtech.user.domain.model.User;
import com.bigtech.user.interfaces.rest.dto.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserRestMapper {

    UserResponse toResponse(final User user);
}
