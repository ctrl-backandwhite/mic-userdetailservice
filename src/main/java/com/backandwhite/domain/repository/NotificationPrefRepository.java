package com.backandwhite.domain.repository;

import com.backandwhite.domain.model.UserNotificationPref;

import java.util.Optional;

public interface NotificationPrefRepository {

    UserNotificationPref save(UserNotificationPref pref);

    UserNotificationPref update(UserNotificationPref pref);

    Optional<UserNotificationPref> findByUserId(String userId);
}
