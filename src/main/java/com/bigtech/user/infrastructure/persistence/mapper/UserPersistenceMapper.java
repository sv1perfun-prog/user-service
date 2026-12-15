package com.bigtech.user.infrastructure.persistence.mapper;

import com.bigtech.user.domain.model.User;
import com.bigtech.user.infrastructure.persistence.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserPersistenceMapper {

    UserEntity toEntity(final User user);

    User toDomain(final UserEntity entity);
}
