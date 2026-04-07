package com.backandwhite.domain.repository;

import com.backandwhite.common.domain.model.PageResult;
import com.backandwhite.domain.model.UserFavorite;

import java.util.Optional;

public interface FavoriteRepository {

    UserFavorite save(UserFavorite favorite);

    Optional<UserFavorite> findByUserIdAndProductId(String userId, String productId);

    PageResult<UserFavorite> findByUserId(String userId, int page, int size, String sortBy, boolean ascending);

    void deleteByUserIdAndProductId(String userId, String productId);

    boolean existsByUserIdAndProductId(String userId, String productId);
}
