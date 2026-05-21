package com.backandwhite.infrastructure.db.postgres.repository.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.backandwhite.common.domain.model.PageResult;
import com.backandwhite.domain.model.UserProfile;
import com.backandwhite.infrastructure.db.postgres.entity.UserProfileEntity;
import com.backandwhite.infrastructure.db.postgres.mapper.ProfileInfraMapper;
import com.backandwhite.infrastructure.db.postgres.repository.UserProfileJpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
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
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class ProfileRepositoryImplTest {

    @Mock
    private UserProfileJpaRepository jpaRepository;

    @Mock
    private ProfileInfraMapper mapper;

    @InjectMocks
    private ProfileRepositoryImpl repository;

    private UserProfile domain() {
        return UserProfile.builder().id("pr1").userId("u1").firstName("Ada").build();
    }

    private UserProfileEntity entity() {
        UserProfileEntity e = new UserProfileEntity();
        e.setId("pr1");
        return e;
    }

    @Test
    void save_assignsRandomId_whenIdNull() {
        UserProfile d = domain();
        UserProfileEntity e = new UserProfileEntity();
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(any(UserProfileEntity.class))).thenAnswer(i -> i.getArgument(0));
        when(mapper.toDomain(any(UserProfileEntity.class))).thenReturn(d);

        UserProfile out = repository.save(d);
        assertThat(out).isSameAs(d);
        assertThat(e.getId()).isNotBlank();
    }

    @Test
    void save_assignsRandomId_whenIdBlank() {
        UserProfile d = domain();
        UserProfileEntity e = new UserProfileEntity();
        e.setId("");
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(any(UserProfileEntity.class))).thenAnswer(i -> i.getArgument(0));
        when(mapper.toDomain(any(UserProfileEntity.class))).thenReturn(d);

        repository.save(d);
        assertThat(e.getId()).isNotBlank();
    }

    @Test
    void save_keepsExistingId() {
        UserProfile d = domain();
        UserProfileEntity e = entity();
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(e)).thenReturn(e);
        when(mapper.toDomain(e)).thenReturn(d);

        repository.save(d);
        assertThat(e.getId()).isEqualTo("pr1");
    }

    @Test
    void update_keepsId() {
        UserProfile d = domain();
        UserProfileEntity e = entity();
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(e)).thenReturn(e);
        when(mapper.toDomain(e)).thenReturn(d);

        assertThat(repository.update(d)).isSameAs(d);
        assertThat(e.getId()).isEqualTo("pr1");
    }

    @Test
    void findById_present() {
        UserProfileEntity e = entity();
        UserProfile d = domain();
        when(jpaRepository.findById("pr1")).thenReturn(Optional.of(e));
        when(mapper.toDomain(e)).thenReturn(d);
        assertThat(repository.findById("pr1")).contains(d);
    }

    @Test
    void findById_empty() {
        when(jpaRepository.findById("x")).thenReturn(Optional.empty());
        assertThat(repository.findById("x")).isEmpty();
    }

    @Test
    void findByUserId_present() {
        UserProfileEntity e = entity();
        UserProfile d = domain();
        when(jpaRepository.findByUserId("u1")).thenReturn(Optional.of(e));
        when(mapper.toDomain(e)).thenReturn(d);
        assertThat(repository.findByUserId("u1")).contains(d);
    }

    @Test
    void findByUserId_empty() {
        when(jpaRepository.findByUserId("x")).thenReturn(Optional.empty());
        assertThat(repository.findByUserId("x")).isEmpty();
    }

    @SuppressWarnings("unchecked")
    @Test
    void findAll_ascending_withCustomSortBy() {
        Page<UserProfileEntity> page = new PageImpl<>(List.of(entity()));
        when(jpaRepository.findAll(any(Specification.class),
                argThat((Pageable p) -> p != null && p.getSort().getOrderFor("firstName") != null
                        && p.getSort().getOrderFor("firstName").getDirection() == Sort.Direction.ASC)))
                .thenReturn(page);
        when(mapper.toDomain(any(UserProfileEntity.class))).thenReturn(domain());

        PageResult<UserProfile> out = repository.findAll(0, 10, "firstName", true, Map.of("search", "ada"));
        assertThat(out.content()).hasSize(1);
    }

    @SuppressWarnings("unchecked")
    @Test
    void findAll_descending_withDefaultSort() {
        Page<UserProfileEntity> page = new PageImpl<>(List.of(entity()));
        when(jpaRepository.findAll(any(Specification.class),
                argThat((Pageable p) -> p != null && p.getSort().getOrderFor("createdAt") != null
                        && p.getSort().getOrderFor("createdAt").getDirection() == Sort.Direction.DESC)))
                .thenReturn(page);
        when(mapper.toDomain(any(UserProfileEntity.class))).thenReturn(domain());

        PageResult<UserProfile> out = repository.findAll(0, 10, null, false, null);
        assertThat(out.content()).hasSize(1);
    }

    @SuppressWarnings("unchecked")
    @Test
    void findAll_blankSortBy_fallsBackToCreatedAt() {
        Page<UserProfileEntity> page = new PageImpl<>(List.of());
        when(jpaRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        PageResult<UserProfile> out = repository.findAll(0, 10, "  ", false, Map.of());
        assertThat(out.content()).isEmpty();
    }

    @Test
    void deleteByUserId_delegates() {
        repository.deleteByUserId("u1");
        verify(jpaRepository).deleteByUserId("u1");
    }

    @Test
    void updateLoyaltyPoints_delegates() {
        repository.updateLoyaltyPoints("u1", 500);
        verify(jpaRepository).updateLoyaltyPointsByUserId("u1", 500);
    }

    @Test
    void updateLastOrderDate_delegates() {
        Instant now = Instant.parse("2026-04-29T10:00:00Z");
        repository.updateLastOrderDate("u1", now);
        verify(jpaRepository).updateLastOrderDateByUserId("u1", now);
    }
}
