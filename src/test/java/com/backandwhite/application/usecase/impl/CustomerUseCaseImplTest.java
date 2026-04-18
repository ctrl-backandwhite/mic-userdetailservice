package com.backandwhite.application.usecase.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.backandwhite.common.domain.model.PageResult;
import com.backandwhite.common.domain.valueobject.Money;
import com.backandwhite.common.exception.EntityNotFoundException;
import com.backandwhite.domain.model.Customer;
import com.backandwhite.domain.model.UserProfile;
import com.backandwhite.domain.repository.ProfileRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CustomerUseCaseImplTest {

    @Mock
    private ProfileRepository profileRepository;

    @InjectMocks
    private CustomerUseCaseImpl useCase;

    @Test
    void listCustomers_mapsProfilePageToCustomerPage() {
        UserProfile profile = UserProfile.builder().id("p1").userId("u1").phone("+111")
                .birthDate(LocalDate.of(1990, 1, 1)).avatarUrl("av").loyaltyPoints(5).memberSince(Instant.EPOCH)
                .totalOrders(2).totalSpent(Money.of(new BigDecimal("100.00"))).lastOrderDate(Instant.EPOCH)
                .createdAt(Instant.EPOCH).updatedAt(Instant.EPOCH).build();
        PageResult<UserProfile> profilesPage = new PageResult<>(List.of(profile), 1, 1, 0, 20, false, false);
        when(profileRepository.findAll(anyInt(), anyInt(), anyString(), anyBoolean(), anyMap()))
                .thenReturn(profilesPage);

        PageResult<Customer> result = useCase.listCustomers(0, 20, "createdAt", false, Map.of());

        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.content()).hasSize(1);
        Customer c = result.content().get(0);
        assertThat(c.getUserId()).isEqualTo("u1");
        assertThat(c.getTotalSpent()).isEqualByComparingTo("100.00");
        assertThat(c.getLoyaltyPoints()).isEqualTo(5);
    }

    @Test
    void listCustomers_handlesNullTotalSpent() {
        UserProfile profile = UserProfile.builder().id("p1").userId("u1").totalSpent(null).build();
        PageResult<UserProfile> profilesPage = new PageResult<>(List.of(profile), 1, 1, 0, 20, false, false);
        when(profileRepository.findAll(anyInt(), anyInt(), anyString(), anyBoolean(), anyMap()))
                .thenReturn(profilesPage);

        PageResult<Customer> result = useCase.listCustomers(0, 20, "createdAt", false, Map.of());

        assertThat(result.content().get(0).getTotalSpent()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void getCustomer_whenFound_returnsCustomer() {
        UserProfile profile = UserProfile.builder().id("p1").userId("u1").totalSpent(Money.of(new BigDecimal("10.00")))
                .build();
        when(profileRepository.findByUserId("u1")).thenReturn(Optional.of(profile));

        Customer result = useCase.getCustomer("u1");

        assertThat(result.getUserId()).isEqualTo("u1");
        assertThat(result.getTotalSpent()).isEqualByComparingTo("10.00");
    }

    @Test
    void getCustomer_whenNotFound_throwsEntityNotFound() {
        when(profileRepository.findByUserId("u1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getCustomer("u1")).isInstanceOf(EntityNotFoundException.class);
    }
}
