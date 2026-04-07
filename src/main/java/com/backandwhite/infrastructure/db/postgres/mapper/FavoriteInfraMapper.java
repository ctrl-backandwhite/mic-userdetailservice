package com.backandwhite.infrastructure.db.postgres.mapper;

import com.backandwhite.domain.model.UserFavorite;
import com.backandwhite.infrastructure.db.postgres.entity.UserFavoriteEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FavoriteInfraMapper {

    UserFavorite toDomain(UserFavoriteEntity entity);

    UserFavoriteEntity toEntity(UserFavorite domain);
}
