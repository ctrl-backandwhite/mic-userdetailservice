package com.backandwhite.api.dto.in;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationPrefDtoIn {

    private boolean emailOrders;
    private boolean emailPromos;
    private boolean smsOrders;
    private boolean smsPromos;
}
