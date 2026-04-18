package com.backandwhite.api.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.backandwhite.api.dto.in.NotificationPrefDtoIn;
import com.backandwhite.api.dto.out.NotificationPrefDtoOut;
import com.backandwhite.api.mapper.NotificationPrefApiMapper;
import com.backandwhite.application.usecase.NotificationPrefUseCase;
import com.backandwhite.domain.model.UserNotificationPref;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class NotificationPrefControllerTest {

    @Mock
    private NotificationPrefUseCase useCase;

    @Mock
    private NotificationPrefApiMapper mapper;

    @InjectMocks
    private NotificationPrefController controller;

    @Test
    void getMyPreferences_returnsOk() {
        UserNotificationPref pref = UserNotificationPref.builder().id("n1").build();
        NotificationPrefDtoOut dto = NotificationPrefDtoOut.builder().id("n1").build();
        when(useCase.getOrCreate("u1")).thenReturn(pref);
        when(mapper.toDto(pref)).thenReturn(dto);

        ResponseEntity<NotificationPrefDtoOut> response = controller.getMyPreferences("tkn", "u1");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dto);
    }

    @Test
    void updateMyPreferences_returnsOk() {
        NotificationPrefDtoIn dtoIn = NotificationPrefDtoIn.builder().emailOrders(true).build();
        UserNotificationPref domain = UserNotificationPref.builder().emailOrders(true).build();
        UserNotificationPref updated = UserNotificationPref.builder().id("n1").emailOrders(true).build();
        NotificationPrefDtoOut dtoOut = NotificationPrefDtoOut.builder().id("n1").build();
        when(mapper.toDomain(dtoIn)).thenReturn(domain);
        when(useCase.update("u1", domain)).thenReturn(updated);
        when(mapper.toDto(updated)).thenReturn(dtoOut);

        ResponseEntity<NotificationPrefDtoOut> response = controller.updateMyPreferences("tkn", "u1", dtoIn);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dtoOut);
    }
}
