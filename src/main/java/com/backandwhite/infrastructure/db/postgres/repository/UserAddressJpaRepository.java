package com.backandwhite.infrastructure.db.postgres.repository;

import com.backandwhite.infrastructure.db.postgres.entity.UserAddressEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface UserAddressJpaRepository extends JpaRepository<UserAddressEntity, String> {

    List<UserAddressEntity> findByUserIdOrderByIsDefaultDescCreatedAtDesc(String userId);

    int countByUserId(String userId);

    @Modifying
    @Query("UPDATE UserAddressEntity a SET a.isDefault = false WHERE a.userId = :userId AND a.isDefault = true")
    void clearDefaultByUserId(String userId);
}
