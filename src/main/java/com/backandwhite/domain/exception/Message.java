package com.backandwhite.domain.exception;

import com.backandwhite.common.exception.BusinessException;
import com.backandwhite.common.exception.EntityNotFoundException;
import lombok.Getter;
import lombok.extern.log4j.Log4j2;

@Log4j2
@Getter
public enum Message {

    PROFILE_NOT_FOUND("UD001", "User profile not found for user: %s"), ADDRESS_LIMIT_EXCEEDED("UD002",
            "Maximum number of addresses (10) reached for user: %s"), ADDRESS_NOT_OWNED("UD003",
                    "Address %s does not belong to user %s"), PAYMENT_METHOD_NOT_OWNED("UD004",
                            "Payment method %s does not belong to user %s"), FAVORITE_ALREADY_EXISTS("UD005",
                                    "Product %s is already in favorites for user %s"), NOTIFICATION_PREF_NOT_FOUND(
                                            "UD006",
                                            "Notification preferences not found for user: %s"), CUSTOMER_NOT_FOUND(
                                                    "UD007", "Customer not found: %s"), INVALID_DOCUMENT_TYPE("UD008",
                                                            "Invalid document type: %s"), PAYMENT_METHOD_LIMIT_EXCEEDED(
                                                                    "UD009",
                                                                    "Maximum number of payment methods (10) reached for user: %s");

    private final String code;
    private final String detail;

    Message(String code, String detail) {
        this.code = code;
        this.detail = detail;
    }

    public BusinessException toBusinessException(Object... args) {
        String formatted = String.format(detail, args);
        log.warn("[{}] {}", code, formatted);
        return new BusinessException(code, formatted);
    }

    public EntityNotFoundException toEntityNotFound(Object... args) {
        String formatted = String.format(detail, args);
        log.warn("[{}] {}", code, formatted);
        return new EntityNotFoundException(code, formatted);
    }
}
