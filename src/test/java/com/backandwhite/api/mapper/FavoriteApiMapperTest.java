package com.backandwhite.api.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.backandwhite.api.dto.out.FavoriteDtoOut;
import com.backandwhite.domain.model.UserFavorite;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class FavoriteApiMapperTest {

    private final FavoriteApiMapper mapper = Mappers.getMapper(FavoriteApiMapper.class);

    @Test
    void toDto_nullInput_returnsNull() {
        assertThat(mapper.toDto(null)).isNull();
    }

    @Test
    void toDto_mapsAllFields() {
        UserFavorite domain = UserFavorite.builder().id("f1").userId("u1").productId("p1").createdAt(Instant.EPOCH)
                .build();

        FavoriteDtoOut dto = mapper.toDto(domain);

        assertThat(dto.getId()).isEqualTo("f1");
        assertThat(dto.getUserId()).isEqualTo("u1");
        assertThat(dto.getProductId()).isEqualTo("p1");
        assertThat(dto.getCreatedAt()).isEqualTo(Instant.EPOCH);
    }
}
