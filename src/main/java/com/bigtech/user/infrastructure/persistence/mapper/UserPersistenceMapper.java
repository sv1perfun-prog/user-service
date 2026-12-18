package com.bigtech.user.infrastructure.persistence.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import com.bigtech.user.domain.model.User;
import com.bigtech.user.infrastructure.persistence.UserEntity;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserPersistenceMapper {

    // MapStruct takes the copyWith... methods of the User record for setters, so they are skipped.
    String COPY_WITH_ROLE = "copyWithRole";
    String COPY_WITH_PASSWORD_HASH = "copyWithPasswordHash";
    String COPY_WITH_GOOGLE_SUBJECT = "copyWithGoogleSubject";

    UserEntity toEntity(User user);

    @Mapping(target = COPY_WITH_ROLE, ignore = true)
    @Mapping(target = COPY_WITH_PASSWORD_HASH, ignore = true)
    @Mapping(target = COPY_WITH_GOOGLE_SUBJECT, ignore = true)
    User toDomain(UserEntity entity);
}
