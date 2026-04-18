package com.backandwhite.application.usecase.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.backandwhite.domain.model.UserNotificationPref;
import com.backandwhite.domain.repository.NotificationPrefRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationPrefUseCaseImplTest {

    @Mock
    private NotificationPrefRepository repository;

    @InjectMocks
    private NotificationPrefUseCaseImpl useCase;

    @Test
    void getOrCreate_whenExists_returnsExisting() {
        UserNotificationPref existing = UserNotificationPref.builder().id("n1").userId("u1").build();
        when(repository.findByUserId("u1")).thenReturn(Optional.of(existing));

        UserNotificationPref result = useCase.getOrCreate("u1");

        assertThat(result).isSameAs(existing);
        verify(repository, never()).save(any());
    }

    @Test
    void getOrCreate_whenNotExists_createsDefault() {
        when(repository.findByUserId("u1")).thenReturn(Optional.empty());
        when(repository.save(any(UserNotificationPref.class))).thenAnswer(inv -> inv.getArgument(0));

        UserNotificationPref result = useCase.getOrCreate("u1");

        ArgumentCaptor<UserNotificationPref> captor = ArgumentCaptor.forClass(UserNotificationPref.class);
        verify(repository).save(captor.capture());
        UserNotificationPref saved = captor.getValue();
        assertThat(saved.getUserId()).isEqualTo("u1");
        assertThat(saved.isEmailOrders()).isTrue();
        assertThat(saved.isEmailPromos()).isFalse();
        assertThat(saved.isSmsOrders()).isFalse();
        assertThat(saved.isSmsPromos()).isFalse();
        assertThat(result).isEqualTo(saved);
    }

    @Test
    void update_updatesAllFlags() {
        UserNotificationPref existing = UserNotificationPref.builder().id("n1").userId("u1").emailOrders(true)
                .emailPromos(false).smsOrders(false).smsPromos(false).build();
        when(repository.findByUserId("u1")).thenReturn(Optional.of(existing));
        when(repository.update(any(UserNotificationPref.class))).thenAnswer(inv -> inv.getArgument(0));

        UserNotificationPref incoming = UserNotificationPref.builder().emailOrders(false).emailPromos(true)
                .smsOrders(true).smsPromos(true).build();

        UserNotificationPref result = useCase.update("u1", incoming);

        assertThat(result.isEmailOrders()).isFalse();
        assertThat(result.isEmailPromos()).isTrue();
        assertThat(result.isSmsOrders()).isTrue();
        assertThat(result.isSmsPromos()).isTrue();
    }
}
