package com.backandwhite.infrastructure.db.postgres.repository;

import com.backandwhite.infrastructure.db.postgres.entity.UserProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface UserProfileJpaRepository extends JpaRepository<UserProfileEntity, String>,
        JpaSpecificationExecutor<UserProfileEntity> {

    Optional<UserProfileEntity> findByUserId(String userId);

    void deleteByUserId(String userId);
}
