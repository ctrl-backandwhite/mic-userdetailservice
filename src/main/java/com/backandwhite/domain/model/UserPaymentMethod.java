package com.backandwhite.domain.model;

import com.backandwhite.domain.valueobject.PaymentMethodType;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.With;

@Data
@With
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPaymentMethod {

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
    private String stripePaymentMethodId;
    private Boolean isDefault;
    private Instant createdAt;
    private Instant updatedAt;
}
