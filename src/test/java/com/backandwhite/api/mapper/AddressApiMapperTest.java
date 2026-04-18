package com.backandwhite.api.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.backandwhite.api.dto.in.UserAddressDtoIn;
import com.backandwhite.api.dto.out.UserAddressDtoOut;
import com.backandwhite.domain.model.UserAddress;
import com.backandwhite.domain.valueobject.AddressType;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class AddressApiMapperTest {

    private final AddressApiMapper mapper = Mappers.getMapper(AddressApiMapper.class);

    @Test
    void toDto_nullInput_returnsNull() {
        assertThat(mapper.toDto(null)).isNull();
    }

    @Test
    void toDto_mapsAllFields() {
        UserAddress domain = UserAddress.builder().id("a1").userId("u1").label("Home").type(AddressType.HOME)
                .line1("L1").line2("L2").city("Madrid").state("M").postalCode("28000").country("ES").phone("999")
                .isDefault(true).storeId("s1").pickupPointId("p1").build();

        UserAddressDtoOut dto = mapper.toDto(domain);

        assertThat(dto.getId()).isEqualTo("a1");
        assertThat(dto.getType()).isEqualTo(AddressType.HOME);
        assertThat(dto.getCity()).isEqualTo("Madrid");
        assertThat(dto.getIsDefault()).isTrue();
    }

    @Test
    void toDomain_nullInput_returnsNull() {
        assertThat(mapper.toDomain(null)).isNull();
    }

    @Test
    void toDomain_mapsFields() {
        UserAddressDtoIn dto = UserAddressDtoIn.builder().label("W").type(AddressType.STORE_PICKUP).line1("x")
                .city("BCN").isDefault(false).build();

        UserAddress domain = mapper.toDomain(dto);

        assertThat(domain.getLabel()).isEqualTo("W");
        assertThat(domain.getType()).isEqualTo(AddressType.STORE_PICKUP);
        assertThat(domain.getLine1()).isEqualTo("x");
        assertThat(domain.getCity()).isEqualTo("BCN");
    }
}
