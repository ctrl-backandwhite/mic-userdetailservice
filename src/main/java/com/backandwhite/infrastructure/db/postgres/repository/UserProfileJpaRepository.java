package com.backandwhite.infrastructure.db.postgres.repository;

import com.backandwhite.infrastructure.db.postgres.entity.UserProfileEntity;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserProfileJpaRepository
        extends
            JpaRepository<UserProfileEntity, String>,
            JpaSpecificationExecutor<UserProfileEntity> {

    Optional<UserProfileEntity> findByUserId(String userId);

    void deleteByUserId(String userId);

    @Modifying
    @Query("UPDATE UserProfileEntity u SET u.loyaltyPoints = :points WHERE u.userId = :userId")
    void updateLoyaltyPointsByUserId(@Param("userId") String userId, @Param("points") int points);

    @Modifying
    @Query("UPDATE UserProfileEntity u SET u.lastOrderDate = :deliveredAt WHERE u.userId = :userId")
    void updateLastOrderDateByUserId(@Param("userId") String userId, @Param("deliveredAt") Instant deliveredAt);
}
