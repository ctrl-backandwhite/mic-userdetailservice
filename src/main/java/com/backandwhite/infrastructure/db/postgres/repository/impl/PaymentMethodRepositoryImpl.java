package com.backandwhite.infrastructure.db.postgres.repository.impl;

import com.backandwhite.domain.model.UserPaymentMethod;
import com.backandwhite.domain.repository.PaymentMethodRepository;
import com.backandwhite.infrastructure.db.postgres.entity.UserPaymentMethodEntity;
import com.backandwhite.infrastructure.db.postgres.mapper.PaymentMethodInfraMapper;
import com.backandwhite.infrastructure.db.postgres.repository.UserPaymentMethodJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class PaymentMethodRepositoryImpl implements PaymentMethodRepository {

    private final UserPaymentMethodJpaRepository jpaRepository;
    private final PaymentMethodInfraMapper mapper;

    @Override
    public UserPaymentMethod save(UserPaymentMethod paymentMethod) {
        UserPaymentMethodEntity entity = mapper.toEntity(paymentMethod);
        if (entity.getId() == null || entity.getId().isBlank()) {
            entity.setId(UUID.randomUUID().toString());
        }
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<UserPaymentMethod> findById(String id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<UserPaymentMethod> findByUserId(String userId) {
        return jpaRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public int countByUserId(String userId) {
        return jpaRepository.countByUserId(userId);
    }

    @Override
    public void deleteById(String id) {
        jpaRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void clearDefaultByUserId(String userId) {
        jpaRepository.clearDefaultByUserId(userId);
    }
}
