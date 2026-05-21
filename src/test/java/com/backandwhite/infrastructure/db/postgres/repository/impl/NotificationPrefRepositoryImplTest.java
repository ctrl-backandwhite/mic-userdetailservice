package com.backandwhite.infrastructure.db.postgres.repository.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.backandwhite.domain.model.UserNotificationPref;
import com.backandwhite.infrastructure.db.postgres.entity.UserNotificationPrefEntity;
import com.backandwhite.infrastructure.db.postgres.mapper.NotificationPrefInfraMapper;
import com.backandwhite.infrastructure.db.postgres.repository.UserNotificationPrefJpaRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationPrefRepositoryImplTest {

    @Mock
    private UserNotificationPrefJpaRepository jpaRepository;

    @Mock
    private NotificationPrefInfraMapper mapper;

    @InjectMocks
    private NotificationPrefRepositoryImpl repository;

    private UserNotificationPref domain() {
        return UserNotificationPref.builder().id("n1").userId("u1").emailOrders(true).build();
    }

    private UserNotificationPrefEntity entity() {
        UserNotificationPrefEntity e = new UserNotificationPrefEntity();
        e.setId("n1");
        return e;
    }

    @Test
    void save_assignsRandomId_whenIdNull() {
        UserNotificationPref d = domain();
        UserNotificationPrefEntity e = new UserNotificationPrefEntity();
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(any(UserNotificationPrefEntity.class))).thenAnswer(i -> i.getArgument(0));
        when(mapper.toDomain(any(UserNotificationPrefEntity.class))).thenReturn(d);

        UserNotificationPref out = repository.save(d);
        assertThat(out).isSameAs(d);
        assertThat(e.getId()).isNotBlank();
    }

    @Test
    void save_assignsRandomId_whenIdBlank() {
        UserNotificationPref d = domain();
        UserNotificationPrefEntity e = new UserNotificationPrefEntity();
        e.setId("");
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(any(UserNotificationPrefEntity.class))).thenAnswer(i -> i.getArgument(0));
        when(mapper.toDomain(any(UserNotificationPrefEntity.class))).thenReturn(d);

        repository.save(d);
        assertThat(e.getId()).isNotBlank();
    }

    @Test
    void save_keepsExistingId() {
        UserNotificationPref d = domain();
        UserNotificationPrefEntity e = entity();
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(e)).thenReturn(e);
        when(mapper.toDomain(e)).thenReturn(d);

        repository.save(d);
        assertThat(e.getId()).isEqualTo("n1");
    }

    @Test
    void update_keepsId() {
        UserNotificationPref d = domain();
        UserNotificationPrefEntity e = entity();
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(e)).thenReturn(e);
        when(mapper.toDomain(e)).thenReturn(d);

        assertThat(repository.update(d)).isSameAs(d);
        assertThat(e.getId()).isEqualTo("n1");
    }

    @Test
    void findByUserId_present() {
        UserNotificationPrefEntity e = entity();
        UserNotificationPref d = domain();
        when(jpaRepository.findByUserId("u1")).thenReturn(Optional.of(e));
        when(mapper.toDomain(e)).thenReturn(d);

        assertThat(repository.findByUserId("u1")).contains(d);
    }

    @Test
    void findByUserId_empty() {
        when(jpaRepository.findByUserId("x")).thenReturn(Optional.empty());
        assertThat(repository.findByUserId("x")).isEmpty();
    }
}
