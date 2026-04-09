package com.backandwhite.application.usecase;

import com.backandwhite.domain.model.UserProfile;

import java.math.BigDecimal;
import java.time.Instant;

public interface ProfileUseCase {

    UserProfile getOrCreate(String userId);

    UserProfile update(String userId, UserProfile profile);

    UserProfile updateAvatar(String userId, String avatarUrl);

    UserProfile syncIdentity(String userId, String firstName, String lastName, String nickName, String email);

    void incrementOrderMetrics(String userId, BigDecimal orderTotal);

    void updateLastOrderDate(String userId, Instant deliveredAt);

    void updateLoyaltyPoints(String userId, int totalPoints);
}
