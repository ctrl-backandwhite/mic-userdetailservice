package com.backandwhite.domain.repository;

import com.backandwhite.domain.model.UserPaymentMethod;

import java.util.List;
import java.util.Optional;

public interface PaymentMethodRepository {

    UserPaymentMethod save(UserPaymentMethod paymentMethod);

    Optional<UserPaymentMethod> findById(String id);

    List<UserPaymentMethod> findByUserId(String userId);

    int countByUserId(String userId);

    void deleteById(String id);

    void clearDefaultByUserId(String userId);
}
