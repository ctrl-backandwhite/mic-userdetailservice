package com.backandwhite.application.usecase.impl;

import com.backandwhite.common.domain.model.PageResult;
import com.backandwhite.application.usecase.FavoriteUseCase;
import com.backandwhite.domain.model.UserFavorite;
import com.backandwhite.domain.repository.FavoriteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Log4j2
@Service
@RequiredArgsConstructor
public class FavoriteUseCaseImpl implements FavoriteUseCase {

    private final FavoriteRepository favoriteRepository;

    @Override
    public PageResult<UserFavorite> getByUserId(String userId, int page, int size, String sortBy,
            boolean ascending) {
        return favoriteRepository.findByUserId(userId, page, size, sortBy, ascending);
    }

    @Override
    @Transactional
    public UserFavorite add(String userId, String productId) {
        // Idempotent: if already exists, return existing
        return favoriteRepository.findByUserIdAndProductId(userId, productId)
                .orElseGet(() -> {
                    log.info("Adding product {} to favorites for user {}", productId, userId);
                    UserFavorite favorite = UserFavorite.builder()
                            .userId(userId)
                            .productId(productId)
                            .build();
                    return favoriteRepository.save(favorite);
                });
    }

    @Override
    @Transactional
    public void remove(String userId, String productId) {
        favoriteRepository.deleteByUserIdAndProductId(userId, productId);
    }

    @Override
    public boolean isFavorite(String userId, String productId) {
        return favoriteRepository.existsByUserIdAndProductId(userId, productId);
    }
}
