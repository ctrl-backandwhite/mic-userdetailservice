package com.backandwhite.infrastructure.db.postgres.repository;

import com.backandwhite.infrastructure.db.postgres.entity.UserPaymentMethodEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface UserPaymentMethodJpaRepository extends JpaRepository<UserPaymentMethodEntity, String> {

    List<UserPaymentMethodEntity> findByUserIdOrderByIsDefaultDescCreatedAtDesc(String userId);

    int countByUserId(String userId);

    @Modifying
    @Query("UPDATE UserPaymentMethodEntity p SET p.isDefault = false WHERE p.userId = :userId AND p.isDefault = true")
    void clearDefaultByUserId(String userId);
}
