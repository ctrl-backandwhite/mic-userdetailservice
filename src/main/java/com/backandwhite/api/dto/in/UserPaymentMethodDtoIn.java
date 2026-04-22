package com.backandwhite.api.dto.in;

import com.backandwhite.domain.valueobject.PaymentMethodType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPaymentMethodDtoIn {

    @NotNull(message = "Payment method type is required")
    private PaymentMethodType type;

    @Size(max = 100)
    private String label;

    @Size(max = 4, message = "last4 must be exactly 4 digits")
    private String last4;

    @Size(max = 20)
    private String brand;

    private Integer expiryMonth;

    private Integer expiryYear;

    private String paypalEmail;

    private String walletAddress;

    @Size(max = 64)
    private String stripePaymentMethodId;

    private Boolean isDefault;
}
