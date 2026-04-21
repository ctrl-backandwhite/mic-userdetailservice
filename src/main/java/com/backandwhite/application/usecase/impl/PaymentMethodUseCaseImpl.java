package com.backandwhite.application.usecase.impl;

import com.backandwhite.application.usecase.PaymentMethodUseCase;
import com.backandwhite.domain.exception.Message;
import com.backandwhite.domain.model.UserPaymentMethod;
import com.backandwhite.domain.repository.PaymentMethodRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        // Dedup guard: if the user already has an equivalent method (same
        // type + identifying fields), return the existing row instead of
        // creating a duplicate. Idempotent by design so the checkout flow
        // can blindly call POST every time without polluting the list.
        UserPaymentMethod duplicate = findDuplicate(userId, paymentMethod);
        if (duplicate != null) {
            log.info("::> PaymentMethod dedup: user={} already has equivalent method {} — reusing", userId,
                    duplicate.getId());
            return duplicate;
        }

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

    /**
     * Scans the user's existing payment methods for one that matches the incoming
     * payload on the identifying fields (type + brand/last4 for cards, email for
     * PayPal, wallet address for crypto). Returns null if no match — the caller
     * then saves it as new.
     */
    private UserPaymentMethod findDuplicate(String userId, UserPaymentMethod incoming) {
        if (incoming == null || incoming.getType() == null)
            return null;
        List<UserPaymentMethod> existing = paymentMethodRepository.findByUserId(userId);
        for (UserPaymentMethod pm : existing) {
            if (pm.getType() != incoming.getType())
                continue;
            switch (incoming.getType()) {
                case CARD -> {
                    if (eqCaseInsensitive(pm.getBrand(), incoming.getBrand())
                            && eq(pm.getLast4(), incoming.getLast4())) {
                        return pm;
                    }
                }
                case PAYPAL -> {
                    if (eqCaseInsensitive(pm.getPaypalEmail(), incoming.getPaypalEmail())) {
                        return pm;
                    }
                }
                case USDT, BTC -> {
                    if (eq(pm.getWalletAddress(), incoming.getWalletAddress())) {
                        return pm;
                    }
                }
            }
        }
        return null;
    }

    private static boolean eq(String a, String b) {
        return a != null && b != null && a.equals(b);
    }

    private static boolean eqCaseInsensitive(String a, String b) {
        return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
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
