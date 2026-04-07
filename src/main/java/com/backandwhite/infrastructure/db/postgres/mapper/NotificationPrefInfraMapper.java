package com.backandwhite.infrastructure.db.postgres.mapper;

import com.backandwhite.domain.model.UserNotificationPref;
import com.backandwhite.infrastructure.db.postgres.entity.UserNotificationPrefEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NotificationPrefInfraMapper {

    UserNotificationPref toDomain(UserNotificationPrefEntity entity);

    UserNotificationPrefEntity toEntity(UserNotificationPref domain);
}
