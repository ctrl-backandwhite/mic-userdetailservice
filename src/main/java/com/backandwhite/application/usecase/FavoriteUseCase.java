package com.backandwhite.application.usecase;

import com.backandwhite.common.domain.model.PageResult;
import com.backandwhite.domain.model.UserFavorite;

public interface FavoriteUseCase {

    PageResult<UserFavorite> getByUserId(String userId, int page, int size, String sortBy, boolean ascending);

    UserFavorite add(String userId, String productId);

    void remove(String userId, String productId);

    boolean isFavorite(String userId, String productId);
}
