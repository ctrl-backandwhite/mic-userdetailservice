package com.backandwhite.application.usecase.impl;

import com.backandwhite.common.domain.model.PageResult;
import com.backandwhite.application.usecase.CustomerUseCase;
import com.backandwhite.domain.exception.Message;
import com.backandwhite.domain.model.Customer;
import com.backandwhite.domain.model.UserProfile;
import com.backandwhite.domain.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Log4j2
@Service
@RequiredArgsConstructor
public class CustomerUseCaseImpl implements CustomerUseCase {

    private final ProfileRepository profileRepository;

    @Override
    public PageResult<Customer> listCustomers(int page, int size, String sortBy, boolean ascending,
            Map<String, Object> filters) {
        PageResult<UserProfile> profilesPage = profileRepository.findAll(page, size, sortBy, ascending, filters);
        return new PageResult<>(
                profilesPage.content().stream().map(this::toCustomer).toList(),
                profilesPage.totalElements(),
                profilesPage.totalPages(),
                profilesPage.currentPage(),
                profilesPage.pageSize(),
                profilesPage.hasNext(),
                profilesPage.hasPrevious());
    }

    @Override
    public Customer getCustomer(String userId) {
        UserProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> Message.CUSTOMER_NOT_FOUND.toEntityNotFound(userId));
        return toCustomer(profile);
    }

    private Customer toCustomer(UserProfile profile) {
        return Customer.builder()
                .id(profile.getId())
                .userId(profile.getUserId())
                .phone(profile.getPhone())
                .birthDate(profile.getBirthDate())
                .avatarUrl(profile.getAvatarUrl())
                .loyaltyPoints(profile.getLoyaltyPoints())
                .memberSince(profile.getMemberSince())
                .totalOrders(profile.getTotalOrders())
                .totalSpent(profile.getTotalSpent() != null ? profile.getTotalSpent().getAmount() : BigDecimal.ZERO)
                .lastOrderDate(profile.getLastOrderDate())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }
}
