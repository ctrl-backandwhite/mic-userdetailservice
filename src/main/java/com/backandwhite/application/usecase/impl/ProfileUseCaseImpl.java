package com.backandwhite.application.usecase.impl;

import com.backandwhite.application.usecase.ProfileUseCase;
import com.backandwhite.common.domain.valueobject.Money;
import com.backandwhite.domain.model.UserProfile;
import com.backandwhite.domain.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Log4j2
@Service
@RequiredArgsConstructor
public class ProfileUseCaseImpl implements ProfileUseCase {

    private final ProfileRepository profileRepository;

    @Override
    @Transactional
    public UserProfile getOrCreate(String userId) {
        return profileRepository.findByUserId(userId)
                .orElseGet(() -> {
                    log.info("Creating new profile for user: {}", userId);
                    UserProfile newProfile = UserProfile.builder()
                            .userId(userId)
                            .loyaltyPoints(0)
                            .memberSince(Instant.now())
                            .build();
                    return profileRepository.save(newProfile);
                });
    }

    @Override
    @Transactional
    public UserProfile update(String userId, UserProfile profile) {
        UserProfile existing = getOrCreate(userId);
        if (profile.getFirstName() != null)
            existing.setFirstName(profile.getFirstName());
        if (profile.getLastName() != null)
            existing.setLastName(profile.getLastName());
        if (profile.getNickName() != null)
            existing.setNickName(profile.getNickName());
        if (profile.getEmail() != null)
            existing.setEmail(profile.getEmail());
        existing.setPhone(profile.getPhone());
        existing.setBirthDate(profile.getBirthDate());
        existing.setDocumentType(profile.getDocumentType());
        existing.setDocumentNumber(profile.getDocumentNumber());
        if (profile.getAvatarUrl() != null) {
            existing.setAvatarUrl(profile.getAvatarUrl());
        }
        return profileRepository.update(existing);
    }

    @Override
    @Transactional
    public UserProfile updateAvatar(String userId, String avatarUrl) {
        UserProfile existing = getOrCreate(userId);
        existing.setAvatarUrl(avatarUrl);
        return profileRepository.update(existing);
    }

    @Override
    @Transactional
    public UserProfile syncIdentity(String userId, String firstName, String lastName, String nickName, String email) {
        UserProfile existing = getOrCreate(userId);
        if (firstName != null)
            existing.setFirstName(firstName);
        if (lastName != null)
            existing.setLastName(lastName);
        if (nickName != null)
            existing.setNickName(nickName);
        if (email != null)
            existing.setEmail(email);
        existing.setProfileSynced(true);
        log.info("Syncing identity for userId={}: firstName={}, lastName={}, nickName={}, email={}",
                userId, firstName, lastName, nickName, email);
        return profileRepository.update(existing);
    }

    @Override
    @Transactional
    public void incrementOrderMetrics(String userId, BigDecimal orderTotal) {
        UserProfile profile = getOrCreate(userId);
        profile.setTotalOrders(profile.getTotalOrders() + 1);
        Money current = profile.getTotalSpent() != null ? profile.getTotalSpent() : Money.zero();
        profile.setTotalSpent(current.add(Money.of(orderTotal)));
        profileRepository.update(profile);
        log.info("Updated order metrics for userId={}: totalOrders={}, totalSpent={}",
                userId, profile.getTotalOrders(), profile.getTotalSpent());
    }

    @Override
    @Transactional
    public void updateLastOrderDate(String userId, Instant deliveredAt) {
        getOrCreate(userId); // ensure profile exists
        profileRepository.updateLastOrderDate(userId, deliveredAt);
        log.info("Updated lastOrderDate for userId={}: {}", userId, deliveredAt);
    }

    @Override
    @Transactional
    public void updateLoyaltyPoints(String userId, int totalPoints) {
        getOrCreate(userId); // ensure profile exists
        profileRepository.updateLoyaltyPoints(userId, totalPoints);
        log.info("Updated loyaltyPoints for userId={}: {}", userId, totalPoints);
    }
}
