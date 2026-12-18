package com.bigtech.user.infrastructure.persistence.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import com.bigtech.user.domain.model.EmailToken;
import com.bigtech.user.infrastructure.persistence.EmailTokenEntity;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface EmailTokenPersistenceMapper {

    EmailTokenEntity toEntity(EmailToken token);

    EmailToken toDomain(EmailTokenEntity entity);
}
