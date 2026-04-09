package com.backandwhite.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.With;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Data
@With
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    private String id;
    private String userId;
    private String phone;
    private LocalDate birthDate;
    private String avatarUrl;
    private int loyaltyPoints;
    private Instant memberSince;
    private int totalOrders;
    private BigDecimal totalSpent;
    private Instant lastOrderDate;
    private Instant createdAt;
    private Instant updatedAt;
}
