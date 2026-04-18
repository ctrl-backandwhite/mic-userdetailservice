package com.backandwhite.api.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.backandwhite.api.dto.in.SyncIdentityDtoIn;
import com.backandwhite.api.dto.in.UserProfileDtoIn;
import com.backandwhite.api.dto.out.UserProfileDtoOut;
import com.backandwhite.api.mapper.ProfileApiMapper;
import com.backandwhite.application.usecase.ProfileUseCase;
import com.backandwhite.domain.model.UserProfile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class ProfileControllerTest {

    @Mock
    private ProfileUseCase profileUseCase;

    @Mock
    private ProfileApiMapper mapper;

    @InjectMocks
    private ProfileController controller;

    @Test
    void getMyProfile_returnsOk() {
        UserProfile profile = UserProfile.builder().userId("u1").build();
        UserProfileDtoOut dto = UserProfileDtoOut.builder().userId("u1").build();
        when(profileUseCase.getOrCreate("u1")).thenReturn(profile);
        when(mapper.toDto(profile)).thenReturn(dto);

        ResponseEntity<UserProfileDtoOut> response = controller.getMyProfile("tkn", "u1");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dto);
    }

    @Test
    void updateMyProfile_returnsOk() {
        UserProfileDtoIn dtoIn = UserProfileDtoIn.builder().firstName("john").build();
        UserProfile domain = UserProfile.builder().firstName("John").build();
        UserProfile updated = UserProfile.builder().firstName("John").userId("u1").build();
        UserProfileDtoOut dtoOut = UserProfileDtoOut.builder().firstName("John").build();
        when(mapper.toDomain(dtoIn)).thenReturn(domain);
        when(profileUseCase.update("u1", domain)).thenReturn(updated);
        when(mapper.toDto(updated)).thenReturn(dtoOut);

        ResponseEntity<UserProfileDtoOut> response = controller.updateMyProfile("tkn", "u1", dtoIn);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dtoOut);
    }

    @Test
    void updateAvatar_returnsOk() {
        UserProfile updated = UserProfile.builder().avatarUrl("x").build();
        UserProfileDtoOut dtoOut = UserProfileDtoOut.builder().avatarUrl("x").build();
        when(profileUseCase.updateAvatar("u1", "x")).thenReturn(updated);
        when(mapper.toDto(updated)).thenReturn(dtoOut);

        ResponseEntity<UserProfileDtoOut> response = controller.updateAvatar("tkn", "u1", "x");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dtoOut);
    }

    @Test
    void syncIdentity_returnsOk() {
        SyncIdentityDtoIn dtoIn = SyncIdentityDtoIn.builder().firstName("A").lastName("B").nickName("n")
                .email("e@m.com").build();
        UserProfile updated = UserProfile.builder().firstName("A").build();
        UserProfileDtoOut dtoOut = UserProfileDtoOut.builder().firstName("A").build();
        when(profileUseCase.syncIdentity(eq("u1"), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(updated);
        when(mapper.toDto(updated)).thenReturn(dtoOut);

        ResponseEntity<UserProfileDtoOut> response = controller.syncIdentity("tkn", "u1", dtoIn);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dtoOut);
        verify(profileUseCase).syncIdentity("u1", "A", "B", "n", "e@m.com");
    }
}
