package com.backandwhite.domain.repository;

import com.backandwhite.common.domain.model.PageResult;
import com.backandwhite.domain.model.UserProfile;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

public interface ProfileRepository {

    UserProfile save(UserProfile profile);

    UserProfile update(UserProfile profile);

    Optional<UserProfile> findById(String id);

    Optional<UserProfile> findByUserId(String userId);

    PageResult<UserProfile> findAll(int page, int size, String sortBy, boolean ascending,
            Map<String, Object> filters);

    void deleteByUserId(String userId);

    void updateLoyaltyPoints(String userId, int totalPoints);

    void updateLastOrderDate(String userId, Instant deliveredAt);
}
