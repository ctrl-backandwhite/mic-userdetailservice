package com.backandwhite.application.usecase.impl;

import com.backandwhite.application.usecase.NotificationPrefUseCase;
import com.backandwhite.domain.model.UserNotificationPref;
import com.backandwhite.domain.repository.NotificationPrefRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Log4j2
@Service
@RequiredArgsConstructor
public class NotificationPrefUseCaseImpl implements NotificationPrefUseCase {

    private final NotificationPrefRepository notificationPrefRepository;

    @Override
    @Transactional
    public UserNotificationPref getOrCreate(String userId) {
        return findOrCreate(userId);
    }

    /**
     * Internal helper so {@link #update} doesn't call the public
     * {@code getOrCreate} via {@code this} (Sonar S6809). Runs inside the caller's
     * transaction.
     */
    private UserNotificationPref findOrCreate(String userId) {
        return notificationPrefRepository.findByUserId(userId).orElseGet(() -> {
            log.info("Creating default notification preferences for user: {}", userId);
            UserNotificationPref defaults = UserNotificationPref.builder().userId(userId).emailOrders(true)
                    .emailPromos(false).smsOrders(false).smsPromos(false).build();
            return notificationPrefRepository.save(defaults);
        });
    }

    @Override
    @Transactional
    public UserNotificationPref update(String userId, UserNotificationPref pref) {
        UserNotificationPref existing = findOrCreate(userId);
        existing.setEmailOrders(pref.isEmailOrders());
        existing.setEmailPromos(pref.isEmailPromos());
        existing.setSmsOrders(pref.isSmsOrders());
        existing.setSmsPromos(pref.isSmsPromos());
        return notificationPrefRepository.update(existing);
    }
}
