package com.backandwhite.infrastructure.db.postgres.repository.impl;

import com.backandwhite.common.domain.model.PageResult;
import com.backandwhite.domain.model.UserProfile;
import com.backandwhite.domain.repository.ProfileRepository;
import com.backandwhite.infrastructure.db.postgres.entity.UserProfileEntity;
import com.backandwhite.infrastructure.db.postgres.mapper.ProfileInfraMapper;
import com.backandwhite.infrastructure.db.postgres.repository.UserProfileJpaRepository;
import com.backandwhite.infrastructure.db.postgres.specification.CustomerSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ProfileRepositoryImpl implements ProfileRepository {

    private final UserProfileJpaRepository jpaRepository;
    private final ProfileInfraMapper mapper;

    @Override
    public UserProfile save(UserProfile profile) {
        UserProfileEntity entity = mapper.toEntity(profile);
        if (entity.getId() == null || entity.getId().isBlank()) {
            entity.setId(UUID.randomUUID().toString());
        }
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public UserProfile update(UserProfile profile) {
        UserProfileEntity entity = mapper.toEntity(profile);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<UserProfile> findById(String id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<UserProfile> findByUserId(String userId) {
        return jpaRepository.findByUserId(userId).map(mapper::toDomain);
    }

    @Override
    public PageResult<UserProfile> findAll(int page, int size, String sortBy, boolean ascending,
            Map<String, Object> filters) {
        String field = (sortBy != null && !sortBy.isBlank()) ? sortBy : "createdAt";
        Pageable pageable = PageRequest.of(page, size,
                ascending ? Sort.by(field).ascending() : Sort.by(field).descending());
        Specification<UserProfileEntity> spec = CustomerSpecification.fromFilters(filters);
        Page<UserProfileEntity> result = jpaRepository.findAll(spec, pageable);
        return PageResult.from(result, mapper::toDomain);
    }

    @Override
    public void deleteByUserId(String userId) {
        jpaRepository.deleteByUserId(userId);
    }

    @Override
    public void updateLoyaltyPoints(String userId, int totalPoints) {
        jpaRepository.updateLoyaltyPointsByUserId(userId, totalPoints);
    }

    @Override
    public void updateLastOrderDate(String userId, Instant deliveredAt) {
        jpaRepository.updateLastOrderDateByUserId(userId, deliveredAt);
    }
}
