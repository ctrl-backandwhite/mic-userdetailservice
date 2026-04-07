package com.backandwhite.infrastructure.db.postgres.repository.impl;

import com.backandwhite.domain.model.UserAddress;
import com.backandwhite.domain.repository.AddressRepository;
import com.backandwhite.infrastructure.db.postgres.entity.UserAddressEntity;
import com.backandwhite.infrastructure.db.postgres.mapper.AddressInfraMapper;
import com.backandwhite.infrastructure.db.postgres.repository.UserAddressJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class AddressRepositoryImpl implements AddressRepository {

    private final UserAddressJpaRepository jpaRepository;
    private final AddressInfraMapper mapper;

    @Override
    public UserAddress save(UserAddress address) {
        UserAddressEntity entity = mapper.toEntity(address);
        if (entity.getId() == null || entity.getId().isBlank()) {
            entity.setId(UUID.randomUUID().toString());
        }
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public UserAddress update(UserAddress address) {
        UserAddressEntity entity = mapper.toEntity(address);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<UserAddress> findById(String id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<UserAddress> findByUserId(String userId) {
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
