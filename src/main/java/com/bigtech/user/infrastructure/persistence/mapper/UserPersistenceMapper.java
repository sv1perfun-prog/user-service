package com.bigtech.user.infrastructure.persistence.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import com.bigtech.user.domain.model.User;
import com.bigtech.user.infrastructure.persistence.UserEntity;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserPersistenceMapper {

    UserEntity toEntity(User user);

    User toDomain(UserEntity entity);
}
