package com.backandwhite.api.mapper;

import com.backandwhite.api.dto.in.NotificationPrefDtoIn;
import com.backandwhite.api.dto.out.NotificationPrefDtoOut;
import com.backandwhite.domain.model.UserNotificationPref;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NotificationPrefApiMapper {

    NotificationPrefDtoOut toDto(UserNotificationPref domain);

    UserNotificationPref toDomain(NotificationPrefDtoIn dtoIn);
}
