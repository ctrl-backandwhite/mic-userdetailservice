package com.backandwhite.infrastructure.db.postgres.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.backandwhite.domain.model.UserPaymentMethod;
import com.backandwhite.domain.valueobject.PaymentMethodType;
import com.backandwhite.infrastructure.db.postgres.entity.UserPaymentMethodEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class PaymentMethodInfraMapperTest {

    private final PaymentMethodInfraMapper mapper = Mappers.getMapper(PaymentMethodInfraMapper.class);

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
        UserPaymentMethodEntity entity = UserPaymentMethodEntity.builder().id("m1").userId("u1")
                .type(PaymentMethodType.CARD).label("L").last4("1234").brand("VISA").expiryMonth(1).expiryYear(2040)
                .isDefault(true).build();

        UserPaymentMethod domain = mapper.toDomain(entity);

        assertThat(domain.getId()).isEqualTo("m1");
        assertThat(domain.getType()).isEqualTo(PaymentMethodType.CARD);
        assertThat(domain.getLast4()).isEqualTo("1234");
    }

    @Test
    void toEntity_mapsFields() {
        UserPaymentMethod domain = UserPaymentMethod.builder().id("m1").userId("u1").type(PaymentMethodType.PAYPAL)
                .paypalEmail("a@b.com").isDefault(false).build();

        UserPaymentMethodEntity entity = mapper.toEntity(domain);

        assertThat(entity.getId()).isEqualTo("m1");
        assertThat(entity.getType()).isEqualTo(PaymentMethodType.PAYPAL);
        assertThat(entity.getPaypalEmail()).isEqualTo("a@b.com");
    }
}
