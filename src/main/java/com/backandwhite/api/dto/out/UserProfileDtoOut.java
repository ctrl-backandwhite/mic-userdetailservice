package com.backandwhite.api.dto.out;

import com.backandwhite.domain.valueobject.DocumentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDtoOut {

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
    private boolean profileSynced;
    private Instant memberSince;
    private Instant createdAt;
    private Instant updatedAt;
}
