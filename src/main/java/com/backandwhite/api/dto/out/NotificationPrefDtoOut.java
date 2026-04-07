package com.backandwhite.api.dto.out;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationPrefDtoOut {

    private String id;
    private String userId;
    private boolean emailOrders;
    private boolean emailPromos;
    private boolean smsOrders;
    private boolean smsPromos;
    private Instant createdAt;
    private Instant updatedAt;
}
