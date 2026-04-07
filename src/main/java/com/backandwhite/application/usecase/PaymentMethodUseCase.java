package com.backandwhite.application.usecase;

import com.backandwhite.domain.model.UserPaymentMethod;

import java.util.List;

public interface PaymentMethodUseCase {

    List<UserPaymentMethod> getByUserId(String userId);

    UserPaymentMethod create(String userId, UserPaymentMethod paymentMethod);

    void delete(String userId, String methodId);

    UserPaymentMethod update(String userId, String methodId, UserPaymentMethod paymentMethod);

    UserPaymentMethod setDefault(String userId, String methodId);
}
