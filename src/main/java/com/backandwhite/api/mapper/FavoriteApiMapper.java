package com.backandwhite.api.mapper;

import com.backandwhite.api.dto.out.FavoriteDtoOut;
import com.backandwhite.domain.model.UserFavorite;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FavoriteApiMapper {

    FavoriteDtoOut toDto(UserFavorite domain);
}
