package com.backandwhite.infrastructure.db.postgres.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.backandwhite.domain.model.UserFavorite;
import com.backandwhite.infrastructure.db.postgres.entity.UserFavoriteEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class FavoriteInfraMapperTest {

    private final FavoriteInfraMapper mapper = Mappers.getMapper(FavoriteInfraMapper.class);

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
        UserFavoriteEntity entity = UserFavoriteEntity.builder().id("f1").userId("u1").productId("p1").build();

        UserFavorite domain = mapper.toDomain(entity);

        assertThat(domain.getId()).isEqualTo("f1");
        assertThat(domain.getUserId()).isEqualTo("u1");
        assertThat(domain.getProductId()).isEqualTo("p1");
    }

    @Test
    void toEntity_mapsFields() {
        UserFavorite domain = UserFavorite.builder().id("f1").userId("u1").productId("p1").build();

        UserFavoriteEntity entity = mapper.toEntity(domain);

        assertThat(entity.getId()).isEqualTo("f1");
        assertThat(entity.getProductId()).isEqualTo("p1");
    }
}
