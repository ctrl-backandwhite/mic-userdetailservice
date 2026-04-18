package com.backandwhite.api.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.backandwhite.api.dto.in.UserPaymentMethodDtoIn;
import com.backandwhite.api.dto.out.UserPaymentMethodDtoOut;
import com.backandwhite.domain.model.UserPaymentMethod;
import com.backandwhite.domain.valueobject.PaymentMethodType;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class PaymentMethodApiMapperTest {

    private final PaymentMethodApiMapper mapper = Mappers.getMapper(PaymentMethodApiMapper.class);

    @Test
    void toDto_nullInput_returnsNull() {
        assertThat(mapper.toDto(null)).isNull();
    }

    @Test
    void toDto_mapsAllFields() {
        UserPaymentMethod domain = UserPaymentMethod.builder().id("m1").userId("u1").type(PaymentMethodType.CARD)
                .label("L").last4("1234").brand("VISA").expiryMonth(5).expiryYear(2030).paypalEmail("pp@x")
                .walletAddress("w").isDefault(true).build();

        UserPaymentMethodDtoOut dto = mapper.toDto(domain);

        assertThat(dto.getId()).isEqualTo("m1");
        assertThat(dto.getType()).isEqualTo(PaymentMethodType.CARD);
        assertThat(dto.getLast4()).isEqualTo("1234");
        assertThat(dto.getIsDefault()).isTrue();
    }

    @Test
    void toDomain_nullInput_returnsNull() {
        assertThat(mapper.toDomain(null)).isNull();
    }

    @Test
    void toDomain_mapsFields() {
        UserPaymentMethodDtoIn dto = UserPaymentMethodDtoIn.builder().type(PaymentMethodType.PAYPAL).label("L")
                .paypalEmail("pp@x.com").isDefault(false).build();

        UserPaymentMethod domain = mapper.toDomain(dto);

        assertThat(domain.getType()).isEqualTo(PaymentMethodType.PAYPAL);
        assertThat(domain.getPaypalEmail()).isEqualTo("pp@x.com");
        assertThat(domain.getIsDefault()).isFalse();
    }
}
