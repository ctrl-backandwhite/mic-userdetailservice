package com.backandwhite.infrastructure.db.postgres.repository.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.backandwhite.domain.model.UserAddress;
import com.backandwhite.domain.valueobject.AddressType;
import com.backandwhite.infrastructure.db.postgres.entity.UserAddressEntity;
import com.backandwhite.infrastructure.db.postgres.mapper.AddressInfraMapper;
import com.backandwhite.infrastructure.db.postgres.repository.UserAddressJpaRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AddressRepositoryImplTest {

    @Mock
    private UserAddressJpaRepository jpaRepository;

    @Mock
    private AddressInfraMapper mapper;

    @InjectMocks
    private AddressRepositoryImpl repository;

    private UserAddress domain() {
        return UserAddress.builder().id("a1").userId("u1").type(AddressType.HOME).line1("L1").city("Madrid")
                .postalCode("28000").country("ES").build();
    }

    private UserAddressEntity entity() {
        UserAddressEntity e = new UserAddressEntity();
        e.setId("a1");
        return e;
    }

    @Test
    void save_assignsRandomId_whenIdNull() {
        UserAddress d = domain();
        UserAddressEntity e = new UserAddressEntity();
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(any(UserAddressEntity.class))).thenAnswer(i -> i.getArgument(0));
        when(mapper.toDomain(any(UserAddressEntity.class))).thenReturn(d);

        UserAddress out = repository.save(d);

        assertThat(out).isSameAs(d);
        assertThat(e.getId()).isNotBlank();
    }

    @Test
    void save_assignsRandomId_whenIdBlank() {
        UserAddress d = domain();
        UserAddressEntity e = new UserAddressEntity();
        e.setId("");
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(any(UserAddressEntity.class))).thenAnswer(i -> i.getArgument(0));
        when(mapper.toDomain(any(UserAddressEntity.class))).thenReturn(d);

        repository.save(d);

        assertThat(e.getId()).isNotBlank();
    }

    @Test
    void save_keepsExistingId() {
        UserAddress d = domain();
        UserAddressEntity e = entity();
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(e)).thenReturn(e);
        when(mapper.toDomain(e)).thenReturn(d);

        repository.save(d);

        assertThat(e.getId()).isEqualTo("a1");
    }

    @Test
    void update_keepsId() {
        UserAddress d = domain();
        UserAddressEntity e = entity();
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(e)).thenReturn(e);
        when(mapper.toDomain(e)).thenReturn(d);

        assertThat(repository.update(d)).isSameAs(d);
        assertThat(e.getId()).isEqualTo("a1");
    }

    @Test
    void findById_present() {
        UserAddressEntity e = entity();
        UserAddress d = domain();
        when(jpaRepository.findById("a1")).thenReturn(Optional.of(e));
        when(mapper.toDomain(e)).thenReturn(d);

        assertThat(repository.findById("a1")).contains(d);
    }

    @Test
    void findById_empty() {
        when(jpaRepository.findById("x")).thenReturn(Optional.empty());
        assertThat(repository.findById("x")).isEmpty();
    }

    @Test
    void findByUserId_mapsList() {
        UserAddressEntity e = entity();
        UserAddress d = domain();
        when(jpaRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc("u1")).thenReturn(List.of(e));
        when(mapper.toDomain(e)).thenReturn(d);

        assertThat(repository.findByUserId("u1")).containsExactly(d);
    }

    @Test
    void countByUserId_delegates() {
        when(jpaRepository.countByUserId("u1")).thenReturn(3);
        assertThat(repository.countByUserId("u1")).isEqualTo(3);
    }

    // existing private UserAddress update method
    @Test
    void update_withoutSetIdGenerator() {
        UserAddress d = domain();
        UserAddressEntity e = entity();
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(e)).thenReturn(e);
        when(mapper.toDomain(e)).thenReturn(d);

        UserAddress out = repository.update(d);
        assertThat(out).isSameAs(d);
    }

    @Test
    void deleteById_delegates() {
        repository.deleteById("a1");
        verify(jpaRepository).deleteById("a1");
    }

    @Test
    void clearDefaultByUserId_delegates() {
        repository.clearDefaultByUserId("u1");
        verify(jpaRepository).clearDefaultByUserId("u1");
    }
}
