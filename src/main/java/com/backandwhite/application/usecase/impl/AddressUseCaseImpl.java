package com.backandwhite.application.usecase.impl;

import com.backandwhite.application.usecase.AddressUseCase;
import com.backandwhite.domain.exception.Message;
import com.backandwhite.domain.model.UserAddress;
import com.backandwhite.domain.repository.AddressRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Log4j2
@Service
@RequiredArgsConstructor
public class AddressUseCaseImpl implements AddressUseCase {

    private static final int MAX_ADDRESSES = 10;

    private final AddressRepository addressRepository;

    @Override
    public List<UserAddress> getByUserId(String userId) {
        return addressRepository.findByUserId(userId);
    }

    @Override
    @Transactional
    public UserAddress create(String userId, UserAddress address) {
        int count = addressRepository.countByUserId(userId);
        if (count >= MAX_ADDRESSES) {
            throw Message.ADDRESS_LIMIT_EXCEEDED.toBusinessException(userId);
        }

        address.setUserId(userId);

        if (Boolean.TRUE.equals(address.getIsDefault()) || count == 0) {
            addressRepository.clearDefaultByUserId(userId);
            address.setIsDefault(true);
        }

        return addressRepository.save(address);
    }

    @Override
    @Transactional
    public UserAddress update(String userId, String addressId, UserAddress address) {
        UserAddress existing = addressRepository.findById(addressId)
                .orElseThrow(() -> Message.ADDRESS_NOT_OWNED.toEntityNotFound(addressId, userId));

        if (!existing.getUserId().equals(userId)) {
            throw Message.ADDRESS_NOT_OWNED.toBusinessException(addressId, userId);
        }

        existing.setLabel(address.getLabel());
        existing.setType(address.getType());
        existing.setLine1(address.getLine1());
        existing.setLine2(address.getLine2());
        existing.setCity(address.getCity());
        existing.setState(address.getState());
        existing.setPostalCode(address.getPostalCode());
        existing.setCountry(address.getCountry());
        existing.setPhone(address.getPhone());
        existing.setStoreId(address.getStoreId());
        existing.setPickupPointId(address.getPickupPointId());

        return addressRepository.update(existing);
    }

    @Override
    @Transactional
    public void delete(String userId, String addressId) {
        UserAddress existing = addressRepository.findById(addressId)
                .orElseThrow(() -> Message.ADDRESS_NOT_OWNED.toEntityNotFound(addressId, userId));

        if (!existing.getUserId().equals(userId)) {
            throw Message.ADDRESS_NOT_OWNED.toBusinessException(addressId, userId);
        }

        addressRepository.deleteById(addressId);
    }

    @Override
    @Transactional
    public UserAddress setDefault(String userId, String addressId) {
        UserAddress existing = addressRepository.findById(addressId)
                .orElseThrow(() -> Message.ADDRESS_NOT_OWNED.toEntityNotFound(addressId, userId));

        if (!existing.getUserId().equals(userId)) {
            throw Message.ADDRESS_NOT_OWNED.toBusinessException(addressId, userId);
        }

        addressRepository.clearDefaultByUserId(userId);
        existing.setIsDefault(true);
        return addressRepository.update(existing);
    }
}
