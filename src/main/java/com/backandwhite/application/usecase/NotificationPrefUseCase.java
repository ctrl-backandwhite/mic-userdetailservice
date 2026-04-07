package com.backandwhite.application.usecase;

import com.backandwhite.domain.model.UserNotificationPref;

public interface NotificationPrefUseCase {

    UserNotificationPref getOrCreate(String userId);

    UserNotificationPref update(String userId, UserNotificationPref pref);
}
