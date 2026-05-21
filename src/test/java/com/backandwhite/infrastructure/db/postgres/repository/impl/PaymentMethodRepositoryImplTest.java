package com.backandwhite.infrastructure.db.postgres.repository.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.backandwhite.domain.model.UserPaymentMethod;
import com.backandwhite.domain.valueobject.PaymentMethodType;
import com.backandwhite.infrastructure.db.postgres.entity.UserPaymentMethodEntity;
import com.backandwhite.infrastructure.db.postgres.mapper.PaymentMethodInfraMapper;
import com.backandwhite.infrastructure.db.postgres.repository.UserPaymentMethodJpaRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentMethodRepositoryImplTest {

    @Mock
    private UserPaymentMethodJpaRepository jpaRepository;

    @Mock
    private PaymentMethodInfraMapper mapper;

    @InjectMocks
    private PaymentMethodRepositoryImpl repository;

    private UserPaymentMethod domain() {
        return UserPaymentMethod.builder().id("pm1").userId("u1").type(PaymentMethodType.CARD).last4("4242").build();
    }

    private UserPaymentMethodEntity entity() {
        UserPaymentMethodEntity e = new UserPaymentMethodEntity();
        e.setId("pm1");
        return e;
    }

    @Test
    void save_assignsRandomId_whenIdNull() {
        UserPaymentMethod d = domain();
        UserPaymentMethodEntity e = new UserPaymentMethodEntity();
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(any(UserPaymentMethodEntity.class))).thenAnswer(i -> i.getArgument(0));
        when(mapper.toDomain(any(UserPaymentMethodEntity.class))).thenReturn(d);

        UserPaymentMethod out = repository.save(d);
        assertThat(out).isSameAs(d);
        assertThat(e.getId()).isNotBlank();
    }

    @Test
    void save_assignsRandomId_whenIdBlank() {
        UserPaymentMethod d = domain();
        UserPaymentMethodEntity e = new UserPaymentMethodEntity();
        e.setId("");
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(any(UserPaymentMethodEntity.class))).thenAnswer(i -> i.getArgument(0));
        when(mapper.toDomain(any(UserPaymentMethodEntity.class))).thenReturn(d);

        repository.save(d);
        assertThat(e.getId()).isNotBlank();
    }

    @Test
    void save_keepsExistingId() {
        UserPaymentMethod d = domain();
        UserPaymentMethodEntity e = entity();
        when(mapper.toEntity(d)).thenReturn(e);
        when(jpaRepository.save(e)).thenReturn(e);
        when(mapper.toDomain(e)).thenReturn(d);

        repository.save(d);
        assertThat(e.getId()).isEqualTo("pm1");
    }

    @Test
    void findById_present() {
        UserPaymentMethodEntity e = entity();
        UserPaymentMethod d = domain();
        when(jpaRepository.findById("pm1")).thenReturn(Optional.of(e));
        when(mapper.toDomain(e)).thenReturn(d);

        assertThat(repository.findById("pm1")).contains(d);
    }

    @Test
    void findById_empty() {
        when(jpaRepository.findById("x")).thenReturn(Optional.empty());
        assertThat(repository.findById("x")).isEmpty();
    }

    @Test
    void findByUserId_mapsList() {
        UserPaymentMethodEntity e = entity();
        UserPaymentMethod d = domain();
        when(jpaRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc("u1")).thenReturn(List.of(e));
        when(mapper.toDomain(e)).thenReturn(d);

        assertThat(repository.findByUserId("u1")).containsExactly(d);
    }

    @Test
    void countByUserId_delegates() {
        when(jpaRepository.countByUserId("u1")).thenReturn(2);
        assertThat(repository.countByUserId("u1")).isEqualTo(2);
    }

    @Test
    void deleteById_delegates() {
        repository.deleteById("pm1");
        verify(jpaRepository).deleteById("pm1");
    }

    @Test
    void clearDefaultByUserId_delegates() {
        repository.clearDefaultByUserId("u1");
        verify(jpaRepository).clearDefaultByUserId("u1");
    }
}
