package com.backandwhite.application.usecase.impl;

import com.backandwhite.application.usecase.PaymentMethodUseCase;
import com.backandwhite.domain.exception.Message;
import com.backandwhite.domain.model.UserPaymentMethod;
import com.backandwhite.domain.repository.PaymentMethodRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Log4j2
@Service
@RequiredArgsConstructor
public class PaymentMethodUseCaseImpl implements PaymentMethodUseCase {

    private static final int MAX_PAYMENT_METHODS = 10;

    private final PaymentMethodRepository paymentMethodRepository;

    @Override
    public List<UserPaymentMethod> getByUserId(String userId) {
        return paymentMethodRepository.findByUserId(userId);
    }

    @Override
    @Transactional
    public UserPaymentMethod create(String userId, UserPaymentMethod paymentMethod) {
        int count = paymentMethodRepository.countByUserId(userId);
        if (count >= MAX_PAYMENT_METHODS) {
            throw Message.PAYMENT_METHOD_LIMIT_EXCEEDED.toBusinessException(userId);
        }

        paymentMethod.setUserId(userId);

        if (Boolean.TRUE.equals(paymentMethod.getIsDefault()) || count == 0) {
            paymentMethodRepository.clearDefaultByUserId(userId);
            paymentMethod.setIsDefault(true);
        }

        return paymentMethodRepository.save(paymentMethod);
    }

    @Override
    @Transactional
    public void delete(String userId, String methodId) {
        UserPaymentMethod existing = paymentMethodRepository.findById(methodId)
                .orElseThrow(() -> Message.PAYMENT_METHOD_NOT_OWNED.toEntityNotFound(methodId, userId));

        if (!existing.getUserId().equals(userId)) {
            throw Message.PAYMENT_METHOD_NOT_OWNED.toBusinessException(methodId, userId);
        }

        paymentMethodRepository.deleteById(methodId);
    }

    @Override
    @Transactional
    public UserPaymentMethod update(String userId, String methodId, UserPaymentMethod incoming) {
        UserPaymentMethod existing = paymentMethodRepository.findById(methodId)
                .orElseThrow(() -> Message.PAYMENT_METHOD_NOT_OWNED.toEntityNotFound(methodId, userId));

        if (!existing.getUserId().equals(userId)) {
            throw Message.PAYMENT_METHOD_NOT_OWNED.toBusinessException(methodId, userId);
        }

        existing.setLabel(incoming.getLabel());
        existing.setLast4(incoming.getLast4());
        existing.setBrand(incoming.getBrand());
        existing.setExpiryMonth(incoming.getExpiryMonth());
        existing.setExpiryYear(incoming.getExpiryYear());
        existing.setPaypalEmail(incoming.getPaypalEmail());
        existing.setWalletAddress(incoming.getWalletAddress());

        return paymentMethodRepository.save(existing);
    }

    @Override
    @Transactional
    public UserPaymentMethod setDefault(String userId, String methodId) {
        UserPaymentMethod existing = paymentMethodRepository.findById(methodId)
                .orElseThrow(() -> Message.PAYMENT_METHOD_NOT_OWNED.toEntityNotFound(methodId, userId));

        if (!existing.getUserId().equals(userId)) {
            throw Message.PAYMENT_METHOD_NOT_OWNED.toBusinessException(methodId, userId);
        }

        paymentMethodRepository.clearDefaultByUserId(userId);
        existing.setIsDefault(true);
        return paymentMethodRepository.save(existing);
    }
}
