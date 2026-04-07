package com.backandwhite.infrastructure.db.postgres.mapper;

import com.backandwhite.domain.model.UserProfile;
import com.backandwhite.infrastructure.db.postgres.entity.UserProfileEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProfileInfraMapper {

    UserProfile toDomain(UserProfileEntity entity);

    UserProfileEntity toEntity(UserProfile domain);
}
