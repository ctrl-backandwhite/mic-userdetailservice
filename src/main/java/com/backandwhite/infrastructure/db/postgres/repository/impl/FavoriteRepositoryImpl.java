package com.backandwhite.infrastructure.db.postgres.repository.impl;

import com.backandwhite.common.domain.model.PageResult;
import com.backandwhite.domain.model.UserFavorite;
import com.backandwhite.domain.repository.FavoriteRepository;
import com.backandwhite.infrastructure.db.postgres.entity.UserFavoriteEntity;
import com.backandwhite.infrastructure.db.postgres.mapper.FavoriteInfraMapper;
import com.backandwhite.infrastructure.db.postgres.repository.UserFavoriteJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class FavoriteRepositoryImpl implements FavoriteRepository {

    private final UserFavoriteJpaRepository jpaRepository;
    private final FavoriteInfraMapper mapper;

    @Override
    public UserFavorite save(UserFavorite favorite) {
        UserFavoriteEntity entity = mapper.toEntity(favorite);
        if (entity.getId() == null || entity.getId().isBlank()) {
            entity.setId(UUID.randomUUID().toString());
        }
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<UserFavorite> findByUserIdAndProductId(String userId, String productId) {
        return jpaRepository.findByUserIdAndProductId(userId, productId).map(mapper::toDomain);
    }

    @Override
    public PageResult<UserFavorite> findByUserId(String userId, int page, int size, String sortBy,
            boolean ascending) {
        String field = (sortBy != null && !sortBy.isBlank()) ? sortBy : "createdAt";
        Pageable pageable = PageRequest.of(page, size,
                ascending ? Sort.by(field).ascending() : Sort.by(field).descending());
        Page<UserFavoriteEntity> result = jpaRepository.findByUserId(userId, pageable);
        return PageResult.from(result, mapper::toDomain);
    }

    @Override
    @Transactional
    public void deleteByUserIdAndProductId(String userId, String productId) {
        jpaRepository.deleteByUserIdAndProductId(userId, productId);
    }

    @Override
    public boolean existsByUserIdAndProductId(String userId, String productId) {
        return jpaRepository.existsByUserIdAndProductId(userId, productId);
    }
}
