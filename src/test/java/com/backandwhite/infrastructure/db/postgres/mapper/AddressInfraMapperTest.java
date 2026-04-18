package com.backandwhite.infrastructure.db.postgres.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.backandwhite.domain.model.UserAddress;
import com.backandwhite.domain.valueobject.AddressType;
import com.backandwhite.infrastructure.db.postgres.entity.UserAddressEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class AddressInfraMapperTest {

    private final AddressInfraMapper mapper = Mappers.getMapper(AddressInfraMapper.class);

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
        UserAddressEntity entity = UserAddressEntity.builder().id("a1").userId("u1").label("Home")
                .type(AddressType.HOME).line1("L1").city("Madrid").postalCode("28000").country("ES").isDefault(true)
                .build();

        UserAddress domain = mapper.toDomain(entity);

        assertThat(domain.getId()).isEqualTo("a1");
        assertThat(domain.getType()).isEqualTo(AddressType.HOME);
        assertThat(domain.getIsDefault()).isTrue();
    }

    @Test
    void toEntity_mapsFields() {
        UserAddress domain = UserAddress.builder().id("a1").userId("u1").label("Home").type(AddressType.HOME)
                .line1("L1").city("Madrid").postalCode("28000").country("ES").isDefault(true).build();

        UserAddressEntity entity = mapper.toEntity(domain);

        assertThat(entity.getId()).isEqualTo("a1");
        assertThat(entity.getCity()).isEqualTo("Madrid");
    }
}
