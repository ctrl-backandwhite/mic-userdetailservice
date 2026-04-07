package com.backandwhite.infrastructure.db.postgres.repository.impl;

import com.backandwhite.domain.model.UserNotificationPref;
import com.backandwhite.domain.repository.NotificationPrefRepository;
import com.backandwhite.infrastructure.db.postgres.entity.UserNotificationPrefEntity;
import com.backandwhite.infrastructure.db.postgres.mapper.NotificationPrefInfraMapper;
import com.backandwhite.infrastructure.db.postgres.repository.UserNotificationPrefJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class NotificationPrefRepositoryImpl implements NotificationPrefRepository {

    private final UserNotificationPrefJpaRepository jpaRepository;
    private final NotificationPrefInfraMapper mapper;

    @Override
    public UserNotificationPref save(UserNotificationPref pref) {
        UserNotificationPrefEntity entity = mapper.toEntity(pref);
        if (entity.getId() == null || entity.getId().isBlank()) {
            entity.setId(UUID.randomUUID().toString());
        }
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public UserNotificationPref update(UserNotificationPref pref) {
        UserNotificationPrefEntity entity = mapper.toEntity(pref);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<UserNotificationPref> findByUserId(String userId) {
        return jpaRepository.findByUserId(userId).map(mapper::toDomain);
    }
}
