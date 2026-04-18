package com.backandwhite.api.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.backandwhite.api.dto.in.UserAddressDtoIn;
import com.backandwhite.api.dto.out.UserAddressDtoOut;
import com.backandwhite.api.mapper.AddressApiMapper;
import com.backandwhite.application.usecase.AddressUseCase;
import com.backandwhite.domain.model.UserAddress;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class AddressControllerTest {

    @Mock
    private AddressUseCase addressUseCase;

    @Mock
    private AddressApiMapper mapper;

    @InjectMocks
    private AddressController controller;

    @Test
    void getMyAddresses_returnsList() {
        UserAddress addr = UserAddress.builder().id("a1").build();
        UserAddressDtoOut dto = UserAddressDtoOut.builder().id("a1").build();
        when(addressUseCase.getByUserId("u1")).thenReturn(List.of(addr));
        when(mapper.toDto(addr)).thenReturn(dto);

        ResponseEntity<List<UserAddressDtoOut>> response = controller.getMyAddresses("tkn", "u1");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsExactly(dto);
    }

    @Test
    void createAddress_returnsCreated() {
        UserAddressDtoIn dtoIn = UserAddressDtoIn.builder().build();
        UserAddress domain = UserAddress.builder().build();
        UserAddress saved = UserAddress.builder().id("a1").build();
        UserAddressDtoOut dtoOut = UserAddressDtoOut.builder().id("a1").build();
        when(mapper.toDomain(dtoIn)).thenReturn(domain);
        when(addressUseCase.create("u1", domain)).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(dtoOut);

        ResponseEntity<UserAddressDtoOut> response = controller.createAddress("tkn", "u1", dtoIn);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isEqualTo(dtoOut);
    }

    @Test
    void updateAddress_returnsOk() {
        UserAddressDtoIn dtoIn = UserAddressDtoIn.builder().build();
        UserAddress domain = UserAddress.builder().build();
        UserAddress updated = UserAddress.builder().id("a1").build();
        UserAddressDtoOut dtoOut = UserAddressDtoOut.builder().id("a1").build();
        when(mapper.toDomain(dtoIn)).thenReturn(domain);
        when(addressUseCase.update("u1", "a1", domain)).thenReturn(updated);
        when(mapper.toDto(updated)).thenReturn(dtoOut);

        ResponseEntity<UserAddressDtoOut> response = controller.updateAddress("tkn", "u1", "a1", dtoIn);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dtoOut);
    }

    @Test
    void deleteAddress_returnsNoContent() {
        ResponseEntity<Void> response = controller.deleteAddress("tkn", "u1", "a1");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(addressUseCase).delete("u1", "a1");
    }

    @Test
    void setDefault_returnsOk() {
        UserAddress updated = UserAddress.builder().id("a1").build();
        UserAddressDtoOut dtoOut = UserAddressDtoOut.builder().id("a1").build();
        when(addressUseCase.setDefault("u1", "a1")).thenReturn(updated);
        when(mapper.toDto(updated)).thenReturn(dtoOut);

        ResponseEntity<UserAddressDtoOut> response = controller.setDefault("tkn", "u1", "a1");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dtoOut);
    }
}
