package com.backandwhite.api.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.backandwhite.api.dto.in.NotificationPrefDtoIn;
import com.backandwhite.api.dto.out.NotificationPrefDtoOut;
import com.backandwhite.domain.model.UserNotificationPref;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class NotificationPrefApiMapperTest {

    private final NotificationPrefApiMapper mapper = Mappers.getMapper(NotificationPrefApiMapper.class);

    @Test
    void toDto_nullInput_returnsNull() {
        assertThat(mapper.toDto(null)).isNull();
    }

    @Test
    void toDto_mapsFlags() {
        UserNotificationPref domain = UserNotificationPref.builder().id("n1").userId("u1").emailOrders(true)
                .emailPromos(false).smsOrders(true).smsPromos(false).build();

        NotificationPrefDtoOut dto = mapper.toDto(domain);

        assertThat(dto.isEmailOrders()).isTrue();
        assertThat(dto.isEmailPromos()).isFalse();
        assertThat(dto.isSmsOrders()).isTrue();
        assertThat(dto.isSmsPromos()).isFalse();
    }

    @Test
    void toDomain_nullInput_returnsNull() {
        assertThat(mapper.toDomain(null)).isNull();
    }

    @Test
    void toDomain_mapsFlags() {
        NotificationPrefDtoIn dto = NotificationPrefDtoIn.builder().emailOrders(true).emailPromos(true).smsOrders(false)
                .smsPromos(true).build();

        UserNotificationPref domain = mapper.toDomain(dto);

        assertThat(domain.isEmailOrders()).isTrue();
        assertThat(domain.isEmailPromos()).isTrue();
        assertThat(domain.isSmsOrders()).isFalse();
        assertThat(domain.isSmsPromos()).isTrue();
    }
}
