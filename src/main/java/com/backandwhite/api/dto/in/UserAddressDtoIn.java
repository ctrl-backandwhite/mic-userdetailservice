package com.backandwhite.api.dto.in;

import com.backandwhite.domain.valueobject.AddressType;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAddressDtoIn {

    @Size(max = 100, message = "Label must be at most 100 characters")
    private String label;

    private AddressType type;

    @Size(max = 255)
    private String line1;

    @Size(max = 255)
    private String line2;

    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String state;

    @Size(max = 20)
    private String postalCode;

    @Size(max = 100)
    private String country;

    @Size(max = 20)
    private String phone;

    private Boolean isDefault;

    private String storeId;

    private String pickupPointId;
}
