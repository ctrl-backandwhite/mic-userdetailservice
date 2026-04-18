package com.backandwhite.application.usecase.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.backandwhite.common.domain.valueobject.Money;
import com.backandwhite.domain.model.UserProfile;
import com.backandwhite.domain.repository.ProfileRepository;
import com.backandwhite.domain.valueobject.DocumentType;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProfileUseCaseImplTest {

    @Mock
    private ProfileRepository profileRepository;

    @InjectMocks
    private ProfileUseCaseImpl useCase;

    private UserProfile baseProfile;

    @BeforeEach
    void setUp() {
        baseProfile = UserProfile.builder().id("p1").userId("u1").firstName("John").lastName("Doe").email("a@b.com")
                .loyaltyPoints(10).totalOrders(2).totalSpent(Money.of(new BigDecimal("50.00")))
                .memberSince(Instant.now()).build();
    }

    @Test
    void getOrCreate_whenExists_returnsExisting() {
        when(profileRepository.findByUserId("u1")).thenReturn(Optional.of(baseProfile));

        UserProfile result = useCase.getOrCreate("u1");

        assertThat(result).isSameAs(baseProfile);
        verify(profileRepository, never()).save(any());
    }

    @Test
    void getOrCreate_whenNotExists_createsNewProfile() {
        when(profileRepository.findByUserId("u1")).thenReturn(Optional.empty());
        when(profileRepository.save(any(UserProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        UserProfile result = useCase.getOrCreate("u1");

        ArgumentCaptor<UserProfile> captor = ArgumentCaptor.forClass(UserProfile.class);
        verify(profileRepository).save(captor.capture());
        UserProfile saved = captor.getValue();
        assertThat(saved.getUserId()).isEqualTo("u1");
        assertThat(saved.getLoyaltyPoints()).isZero();
        assertThat(saved.getMemberSince()).isNotNull();
        assertThat(result).isEqualTo(saved);
    }

    @Test
    void update_fullPayload_updatesAllFieldsAndSaves() {
        when(profileRepository.findByUserId("u1")).thenReturn(Optional.of(baseProfile));
        when(profileRepository.update(any(UserProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        UserProfile incoming = UserProfile.builder().firstName("Jane").lastName("Smith").nickName("jsmith")
                .email("c@d.com").phone("12345").birthDate(LocalDate.of(1990, 1, 1)).documentType(DocumentType.DNI)
                .documentNumber("X1").avatarUrl("url").build();

        UserProfile result = useCase.update("u1", incoming);

        assertThat(result.getFirstName()).isEqualTo("Jane");
        assertThat(result.getLastName()).isEqualTo("Smith");
        assertThat(result.getNickName()).isEqualTo("jsmith");
        assertThat(result.getEmail()).isEqualTo("c@d.com");
        assertThat(result.getPhone()).isEqualTo("12345");
        assertThat(result.getBirthDate()).isEqualTo(LocalDate.of(1990, 1, 1));
        assertThat(result.getDocumentType()).isEqualTo(DocumentType.DNI);
        assertThat(result.getDocumentNumber()).isEqualTo("X1");
        assertThat(result.getAvatarUrl()).isEqualTo("url");
    }

    @Test
    void update_withNullOptionalFields_keepsExistingValuesForThoseAndOverridesOthers() {
        when(profileRepository.findByUserId("u1")).thenReturn(Optional.of(baseProfile));
        when(profileRepository.update(any(UserProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        UserProfile incoming = UserProfile.builder().build();

        UserProfile result = useCase.update("u1", incoming);

        // firstName/lastName/email/nickName remain (null-guarded)
        assertThat(result.getFirstName()).isEqualTo("John");
        assertThat(result.getLastName()).isEqualTo("Doe");
        assertThat(result.getEmail()).isEqualTo("a@b.com");
        // phone/birthDate/documentType/documentNumber are always overwritten
        assertThat(result.getPhone()).isNull();
        assertThat(result.getBirthDate()).isNull();
        assertThat(result.getDocumentType()).isNull();
        assertThat(result.getDocumentNumber()).isNull();
        // avatarUrl not overwritten when null
        assertThat(result.getAvatarUrl()).isNull();
    }

    @Test
    void updateAvatar_updatesAvatarAndPersists() {
        when(profileRepository.findByUserId("u1")).thenReturn(Optional.of(baseProfile));
        when(profileRepository.update(any(UserProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        UserProfile result = useCase.updateAvatar("u1", "new-avatar");

        assertThat(result.getAvatarUrl()).isEqualTo("new-avatar");
        verify(profileRepository).update(baseProfile);
    }

    @Test
    void syncIdentity_setsAllFieldsAndMarksSynced() {
        when(profileRepository.findByUserId("u1")).thenReturn(Optional.of(baseProfile));
        when(profileRepository.update(any(UserProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        UserProfile result = useCase.syncIdentity("u1", "A", "B", "nick", "x@y.com");

        assertThat(result.getFirstName()).isEqualTo("A");
        assertThat(result.getLastName()).isEqualTo("B");
        assertThat(result.getNickName()).isEqualTo("nick");
        assertThat(result.getEmail()).isEqualTo("x@y.com");
        assertThat(result.isProfileSynced()).isTrue();
    }

    @Test
    void syncIdentity_withNullArgs_onlyMarksSynced() {
        when(profileRepository.findByUserId("u1")).thenReturn(Optional.of(baseProfile));
        when(profileRepository.update(any(UserProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        UserProfile result = useCase.syncIdentity("u1", null, null, null, null);

        assertThat(result.getFirstName()).isEqualTo("John");
        assertThat(result.getLastName()).isEqualTo("Doe");
        assertThat(result.getEmail()).isEqualTo("a@b.com");
        assertThat(result.isProfileSynced()).isTrue();
    }

    @Test
    void incrementOrderMetrics_incrementsCounterAndAddsAmount() {
        when(profileRepository.findByUserId("u1")).thenReturn(Optional.of(baseProfile));
        when(profileRepository.update(any(UserProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        useCase.incrementOrderMetrics("u1", new BigDecimal("25.00"));

        assertThat(baseProfile.getTotalOrders()).isEqualTo(3);
        assertThat(baseProfile.getTotalSpent().getAmount()).isEqualByComparingTo("75.00");
        verify(profileRepository).update(baseProfile);
    }

    @Test
    void incrementOrderMetrics_whenTotalSpentNull_initializesFromZero() {
        baseProfile.setTotalSpent(null);
        when(profileRepository.findByUserId("u1")).thenReturn(Optional.of(baseProfile));
        when(profileRepository.update(any(UserProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        useCase.incrementOrderMetrics("u1", new BigDecimal("10.00"));

        assertThat(baseProfile.getTotalSpent().getAmount()).isEqualByComparingTo("10.00");
    }

    @Test
    void updateLastOrderDate_ensuresProfileAndDelegates() {
        when(profileRepository.findByUserId("u1")).thenReturn(Optional.of(baseProfile));
        Instant t = Instant.now();

        useCase.updateLastOrderDate("u1", t);

        verify(profileRepository).updateLastOrderDate("u1", t);
    }

    @Test
    void updateLoyaltyPoints_ensuresProfileAndDelegates() {
        when(profileRepository.findByUserId("u1")).thenReturn(Optional.of(baseProfile));

        useCase.updateLoyaltyPoints("u1", 123);

        verify(profileRepository).updateLoyaltyPoints("u1", 123);
    }

    @Test
    void updateLoyaltyPoints_whenProfileMissing_createsThenUpdates() {
        when(profileRepository.findByUserId("u1")).thenReturn(Optional.empty());
        when(profileRepository.save(any(UserProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        useCase.updateLoyaltyPoints("u1", 5);

        verify(profileRepository).save(any(UserProfile.class));
        verify(profileRepository).updateLoyaltyPoints(eq("u1"), anyInt());
    }
}
