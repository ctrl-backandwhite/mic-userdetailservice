package com.backandwhite.infrastructure.db.postgres.repository.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.backandwhite.common.domain.model.PageResult;
import com.backandwhite.domain.model.UserFavorite;
import com.backandwhite.infrastructure.db.postgres.entity.UserFavoriteEntity;
import com.backandwhite.infrastructure.db.postgres.mapper.FavoriteInfraMapper;
import com.backandwhite.infrastructure.db.postgres.repository.UserFavoriteJpaRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class FavoriteRepositoryImplTest {

    @Mock
    private UserFavoriteJpaRepository jpaRepository;

    @Mock
    private FavoriteInfraMapper mapper;

    @InjectMocks
    private FavoriteRepositoryImpl repository;

    private UserFavorite domain() {
        return UserFavorite.builder().id("f1").userId("u1").productId("p1").build();
    }

    private UserFavoriteEntity entity() {
        UserFavoriteEntity e = new UserFavoriteEntity();
        e.setId("f1");
        return e;
    }

    @Test
    void save_assignsRandomId_whenIdNull() {
        UserFavorite d = domain();
        UserFavoriteEntity e = new UserFavoriteEntity();
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(any(UserFavoriteEntity.class))).thenAnswer(i -> i.getArgument(0));
        when(mapper.toDomain(any(UserFavoriteEntity.class))).thenReturn(d);

        UserFavorite out = repository.save(d);
        assertThat(out).isSameAs(d);
        assertThat(e.getId()).isNotBlank();
    }

    @Test
    void save_assignsRandomId_whenIdBlank() {
        UserFavorite d = domain();
        UserFavoriteEntity e = new UserFavoriteEntity();
        e.setId("");
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(any(UserFavoriteEntity.class))).thenAnswer(i -> i.getArgument(0));
        when(mapper.toDomain(any(UserFavoriteEntity.class))).thenReturn(d);

        repository.save(d);
        assertThat(e.getId()).isNotBlank();
    }

    @Test
    void save_keepsExistingId() {
        UserFavorite d = domain();
        UserFavoriteEntity e = entity();
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(e)).thenReturn(e);
        when(mapper.toDomain(e)).thenReturn(d);

        repository.save(d);
        assertThat(e.getId()).isEqualTo("f1");
    }

    @Test
    void findByUserIdAndProductId_present() {
        when(jpaRepository.findByUserIdAndProductId("u1", "p1")).thenReturn(Optional.of(entity()));
        when(mapper.toDomain(any(UserFavoriteEntity.class))).thenReturn(domain());
        assertThat(repository.findByUserIdAndProductId("u1", "p1")).isPresent();
    }

    @Test
    void findByUserIdAndProductId_empty() {
        when(jpaRepository.findByUserIdAndProductId("u1", "x")).thenReturn(Optional.empty());
        assertThat(repository.findByUserIdAndProductId("u1", "x")).isEmpty();
    }

    @Test
    void findByUserId_paginated_ascending() {
        Page<UserFavoriteEntity> page = new PageImpl<>(List.of(entity()));
        when(jpaRepository.findByUserId(eq("u1"),
                argThat((Pageable p) -> p != null && p.getSort().getOrderFor("createdAt") != null
                        && p.getSort().getOrderFor("createdAt").getDirection() == Sort.Direction.ASC)))
                .thenReturn(page);
        when(mapper.toDomain(any(UserFavoriteEntity.class))).thenReturn(domain());

        PageResult<UserFavorite> result = repository.findByUserId("u1", 0, 10, "createdAt", true);
        assertThat(result.content()).hasSize(1);
    }

    @Test
    void findByUserId_paginated_descending_withDefaultField() {
        Page<UserFavoriteEntity> page = new PageImpl<>(List.of(entity()));
        when(jpaRepository.findByUserId(eq("u1"),
                argThat((Pageable p) -> p != null && p.getSort().getOrderFor("createdAt") != null
                        && p.getSort().getOrderFor("createdAt").getDirection() == Sort.Direction.DESC)))
                .thenReturn(page);
        when(mapper.toDomain(any(UserFavoriteEntity.class))).thenReturn(domain());

        PageResult<UserFavorite> result = repository.findByUserId("u1", 0, 10, null, false);
        assertThat(result.content()).hasSize(1);
    }

    @Test
    void findByUserId_paginated_blankSortBy_fallsBackToCreatedAt() {
        Page<UserFavoriteEntity> page = new PageImpl<>(List.of());
        when(jpaRepository.findByUserId(eq("u1"), any(Pageable.class))).thenReturn(page);

        PageResult<UserFavorite> result = repository.findByUserId("u1", 0, 10, "  ", false);
        assertThat(result.content()).isEmpty();
    }

    @Test
    void deleteByUserIdAndProductId_delegates() {
        repository.deleteByUserIdAndProductId("u1", "p1");
        verify(jpaRepository).deleteByUserIdAndProductId("u1", "p1");
    }

    @Test
    void existsByUserIdAndProductId_delegates() {
        when(jpaRepository.existsByUserIdAndProductId("u1", "p1")).thenReturn(true);
        assertThat(repository.existsByUserIdAndProductId("u1", "p1")).isTrue();
    }
}
