package com.backandwhite.domain.model;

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
public class UserNotificationPref {

    private String id;
    private String userId;
    private boolean emailOrders;
    private boolean emailPromos;
    private boolean smsOrders;
    private boolean smsPromos;
    private Instant createdAt;
    private Instant updatedAt;
}
