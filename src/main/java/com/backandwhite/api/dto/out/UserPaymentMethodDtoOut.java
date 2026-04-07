package com.backandwhite.api.dto.out;

import com.backandwhite.domain.valueobject.PaymentMethodType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPaymentMethodDtoOut {

    private String id;
    private String userId;
    private PaymentMethodType type;
    private String label;
    private String last4;
    private String brand;
    private Integer expiryMonth;
    private Integer expiryYear;
    private String paypalEmail;
    private String walletAddress;
    private Boolean isDefault;
    private Instant createdAt;
    private Instant updatedAt;
}
