package com.backandwhite.domain.model;

import com.backandwhite.common.domain.valueobject.Money;
import com.backandwhite.domain.valueobject.DocumentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.With;

import java.time.Instant;
import java.time.LocalDate;

@Data
@With
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfile {

    private String id;
    private String userId;
    private String firstName;
    private String lastName;
    private String nickName;
    private String email;
    private String phone;
    private LocalDate birthDate;
    private DocumentType documentType;
    private String documentNumber;
    private String avatarUrl;
    private int loyaltyPoints;
    private int totalOrders;
    private Money totalSpent;
    private Instant lastOrderDate;
    private boolean profileSynced;
    private Instant memberSince;
    private Instant createdAt;
    private Instant updatedAt;
}
