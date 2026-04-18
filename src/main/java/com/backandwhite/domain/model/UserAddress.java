package com.backandwhite.domain.model;

import com.backandwhite.domain.valueobject.AddressType;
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
public class UserAddress {

    private String id;
    private String userId;
    private String label;
    private AddressType type;
    private String line1;
    private String line2;
    private String city;
    private String state;
    private String postalCode;
    private String country;
    private String phone;
    private Boolean isDefault;
    private String storeId;
    private String pickupPointId;
    private Instant createdAt;
    private Instant updatedAt;
}
