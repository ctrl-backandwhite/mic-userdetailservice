package com.backandwhite.application.usecase.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.backandwhite.common.exception.BusinessException;
import com.backandwhite.common.exception.EntityNotFoundException;
import com.backandwhite.domain.model.UserPaymentMethod;
import com.backandwhite.domain.repository.PaymentMethodRepository;
import com.backandwhite.domain.valueobject.PaymentMethodType;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentMethodUseCaseImplTest {

    @Mock
    private PaymentMethodRepository repository;

    @InjectMocks
    private PaymentMethodUseCaseImpl useCase;

    private UserPaymentMethod existing;

    @BeforeEach
    void setUp() {
        existing = UserPaymentMethod.builder().id("m1").userId("u1").type(PaymentMethodType.CARD).label("Main")
                .last4("1234").brand("VISA").expiryMonth(12).expiryYear(2030).isDefault(false).build();
    }

    @Test
    void getByUserId_delegatesToRepository() {
        when(repository.findByUserId("u1")).thenReturn(List.of(existing));

        List<UserPaymentMethod> result = useCase.getByUserId("u1");

        assertThat(result).containsExactly(existing);
    }

    @Test
    void create_first_setsDefault() {
        when(repository.countByUserId("u1")).thenReturn(0);
        when(repository.save(any(UserPaymentMethod.class))).thenAnswer(inv -> inv.getArgument(0));

        UserPaymentMethod toCreate = UserPaymentMethod.builder().type(PaymentMethodType.CARD).isDefault(false).build();
        UserPaymentMethod result = useCase.create("u1", toCreate);

        assertThat(result.getIsDefault()).isTrue();
        verify(repository).clearDefaultByUserId("u1");
    }

    @Test
    void create_withDefaultTrue_clearsAndSaves() {
        when(repository.countByUserId("u1")).thenReturn(2);
        when(repository.save(any(UserPaymentMethod.class))).thenAnswer(inv -> inv.getArgument(0));

        UserPaymentMethod toCreate = UserPaymentMethod.builder().type(PaymentMethodType.PAYPAL).isDefault(true).build();
        UserPaymentMethod result = useCase.create("u1", toCreate);

        assertThat(result.getIsDefault()).isTrue();
        verify(repository).clearDefaultByUserId("u1");
    }

    @Test
    void create_additionalNonDefault_saves() {
        when(repository.countByUserId("u1")).thenReturn(3);
        when(repository.save(any(UserPaymentMethod.class))).thenAnswer(inv -> inv.getArgument(0));

        UserPaymentMethod toCreate = UserPaymentMethod.builder().type(PaymentMethodType.PAYPAL).isDefault(false)
                .build();
        UserPaymentMethod result = useCase.create("u1", toCreate);

        assertThat(result.getIsDefault()).isFalse();
        verify(repository, never()).clearDefaultByUserId(any());
    }

    @Test
    void create_whenMaxReached_throws() {
        when(repository.countByUserId("u1")).thenReturn(10);

        UserPaymentMethod toCreate = UserPaymentMethod.builder().type(PaymentMethodType.CARD).build();

        assertThatThrownBy(() -> useCase.create("u1", toCreate)).isInstanceOf(BusinessException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void delete_happyPath() {
        when(repository.findById("m1")).thenReturn(Optional.of(existing));

        useCase.delete("u1", "m1");

        verify(repository).deleteById("m1");
    }

    @Test
    void delete_whenNotFound_throws() {
        when(repository.findById("m1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.delete("u1", "m1")).isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void delete_whenNotOwner_throws() {
        existing.setUserId("other");
        when(repository.findById("m1")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> useCase.delete("u1", "m1")).isInstanceOf(BusinessException.class);
    }

    @Test
    void update_happyPath_appliesFields() {
        when(repository.findById("m1")).thenReturn(Optional.of(existing));
        when(repository.save(any(UserPaymentMethod.class))).thenAnswer(inv -> inv.getArgument(0));

        UserPaymentMethod incoming = UserPaymentMethod.builder().label("New").last4("9999").brand("MC").expiryMonth(1)
                .expiryYear(2040).paypalEmail("pp@x.com").walletAddress("0xabc").build();

        UserPaymentMethod result = useCase.update("u1", "m1", incoming);

        assertThat(result.getLabel()).isEqualTo("New");
        assertThat(result.getLast4()).isEqualTo("9999");
        assertThat(result.getBrand()).isEqualTo("MC");
        assertThat(result.getExpiryMonth()).isEqualTo(1);
        assertThat(result.getExpiryYear()).isEqualTo(2040);
        assertThat(result.getPaypalEmail()).isEqualTo("pp@x.com");
        assertThat(result.getWalletAddress()).isEqualTo("0xabc");
    }

    @Test
    void update_whenNotFound_throws() {
        when(repository.findById("m1")).thenReturn(Optional.empty());

        UserPaymentMethod incoming = UserPaymentMethod.builder().build();

        assertThatThrownBy(() -> useCase.update("u1", "m1", incoming)).isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_whenNotOwner_throws() {
        existing.setUserId("other");
        when(repository.findById("m1")).thenReturn(Optional.of(existing));

        UserPaymentMethod incoming = UserPaymentMethod.builder().build();

        assertThatThrownBy(() -> useCase.update("u1", "m1", incoming)).isInstanceOf(BusinessException.class);
    }

    @Test
    void setDefault_happyPath() {
        when(repository.findById("m1")).thenReturn(Optional.of(existing));
        when(repository.save(any(UserPaymentMethod.class))).thenAnswer(inv -> inv.getArgument(0));

        UserPaymentMethod result = useCase.setDefault("u1", "m1");

        assertThat(result.getIsDefault()).isTrue();
        verify(repository).clearDefaultByUserId("u1");
    }

    @Test
    void setDefault_whenNotFound_throws() {
        when(repository.findById("m1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.setDefault("u1", "m1")).isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void setDefault_whenNotOwner_throws() {
        existing.setUserId("other");
        when(repository.findById("m1")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> useCase.setDefault("u1", "m1")).isInstanceOf(BusinessException.class);
    }
}
