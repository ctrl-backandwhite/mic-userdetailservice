package com.backandwhite.application.usecase;

import com.backandwhite.domain.model.UserAddress;

import java.util.List;

public interface AddressUseCase {

    List<UserAddress> getByUserId(String userId);

    UserAddress create(String userId, UserAddress address);

    UserAddress update(String userId, String addressId, UserAddress address);

    void delete(String userId, String addressId);

    UserAddress setDefault(String userId, String addressId);
}
