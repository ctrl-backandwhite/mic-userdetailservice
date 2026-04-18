package com.backandwhite.infrastructure.db.postgres.repository;

import com.backandwhite.infrastructure.db.postgres.entity.UserNotificationPrefEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserNotificationPrefJpaRepository extends JpaRepository<UserNotificationPrefEntity, String> {

    Optional<UserNotificationPrefEntity> findByUserId(String userId);
}
