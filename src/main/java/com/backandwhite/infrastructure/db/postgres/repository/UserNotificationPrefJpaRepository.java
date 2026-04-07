package com.backandwhite.infrastructure.db.postgres.repository;

import com.backandwhite.infrastructure.db.postgres.entity.UserNotificationPrefEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserNotificationPrefJpaRepository extends JpaRepository<UserNotificationPrefEntity, String> {

    Optional<UserNotificationPrefEntity> findByUserId(String userId);
}
