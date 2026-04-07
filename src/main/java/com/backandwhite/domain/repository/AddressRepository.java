package com.backandwhite.domain.repository;

import com.backandwhite.domain.model.UserAddress;

import java.util.List;
import java.util.Optional;

public interface AddressRepository {

    UserAddress save(UserAddress address);

    UserAddress update(UserAddress address);

    Optional<UserAddress> findById(String id);

    List<UserAddress> findByUserId(String userId);

    int countByUserId(String userId);

    void deleteById(String id);

    void clearDefaultByUserId(String userId);
}
