package com.backandwhite.infrastructure.db.postgres.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.backandwhite.domain.model.UserNotificationPref;
import com.backandwhite.infrastructure.db.postgres.entity.UserNotificationPrefEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class NotificationPrefInfraMapperTest {

    private final NotificationPrefInfraMapper mapper = Mappers.getMapper(NotificationPrefInfraMapper.class);

    @Test
    void toDomain_null_returnsNull() {
        assertThat(mapper.toDomain(null)).isNull();
    }

    @Test
    void toEntity_null_returnsNull() {
        assertThat(mapper.toEntity(null)).isNull();
    }

    @Test
    void toDomain_mapsFields() {
        UserNotificationPrefEntity entity = UserNotificationPrefEntity.builder().id("n1").userId("u1").emailOrders(true)
                .emailPromos(false).smsOrders(true).smsPromos(false).build();

        UserNotificationPref domain = mapper.toDomain(entity);

        assertThat(domain.isEmailOrders()).isTrue();
        assertThat(domain.isSmsOrders()).isTrue();
    }

    @Test
    void toEntity_mapsFields() {
        UserNotificationPref domain = UserNotificationPref.builder().id("n1").userId("u1").emailOrders(true)
                .emailPromos(true).smsOrders(false).smsPromos(true).build();

        UserNotificationPrefEntity entity = mapper.toEntity(domain);

        assertThat(entity.isEmailPromos()).isTrue();
        assertThat(entity.isSmsPromos()).isTrue();
    }
}
