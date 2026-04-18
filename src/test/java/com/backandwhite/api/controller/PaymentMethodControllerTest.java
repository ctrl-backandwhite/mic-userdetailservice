package com.backandwhite.api.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.backandwhite.api.dto.in.UserPaymentMethodDtoIn;
import com.backandwhite.api.dto.out.UserPaymentMethodDtoOut;
import com.backandwhite.api.mapper.PaymentMethodApiMapper;
import com.backandwhite.application.usecase.PaymentMethodUseCase;
import com.backandwhite.domain.model.UserPaymentMethod;
import com.backandwhite.domain.valueobject.PaymentMethodType;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class PaymentMethodControllerTest {

    @Mock
    private PaymentMethodUseCase useCase;

    @Mock
    private PaymentMethodApiMapper mapper;

    @InjectMocks
    private PaymentMethodController controller;

    @Test
    void getMyPaymentMethods_returnsList() {
        UserPaymentMethod m = UserPaymentMethod.builder().id("m1").build();
        UserPaymentMethodDtoOut dto = UserPaymentMethodDtoOut.builder().id("m1").build();
        when(useCase.getByUserId("u1")).thenReturn(List.of(m));
        when(mapper.toDto(m)).thenReturn(dto);

        ResponseEntity<List<UserPaymentMethodDtoOut>> response = controller.getMyPaymentMethods("tkn", "u1");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsExactly(dto);
    }

    @Test
    void createPaymentMethod_returnsCreated() {
        UserPaymentMethodDtoIn dtoIn = UserPaymentMethodDtoIn.builder().type(PaymentMethodType.CARD).build();
        UserPaymentMethod domain = UserPaymentMethod.builder().type(PaymentMethodType.CARD).build();
        UserPaymentMethod saved = UserPaymentMethod.builder().id("m1").type(PaymentMethodType.CARD).build();
        UserPaymentMethodDtoOut dtoOut = UserPaymentMethodDtoOut.builder().id("m1").build();
        when(mapper.toDomain(dtoIn)).thenReturn(domain);
        when(useCase.create("u1", domain)).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(dtoOut);

        ResponseEntity<UserPaymentMethodDtoOut> response = controller.createPaymentMethod("tkn", "u1", dtoIn);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isEqualTo(dtoOut);
    }

    @Test
    void deletePaymentMethod_returnsNoContent() {
        ResponseEntity<Void> response = controller.deletePaymentMethod("tkn", "u1", "m1");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(useCase).delete("u1", "m1");
    }

    @Test
    void updatePaymentMethod_returnsOk() {
        UserPaymentMethodDtoIn dtoIn = UserPaymentMethodDtoIn.builder().type(PaymentMethodType.CARD).build();
        UserPaymentMethod domain = UserPaymentMethod.builder().type(PaymentMethodType.CARD).build();
        UserPaymentMethod updated = UserPaymentMethod.builder().id("m1").build();
        UserPaymentMethodDtoOut dtoOut = UserPaymentMethodDtoOut.builder().id("m1").build();
        when(mapper.toDomain(dtoIn)).thenReturn(domain);
        when(useCase.update("u1", "m1", domain)).thenReturn(updated);
        when(mapper.toDto(updated)).thenReturn(dtoOut);

        ResponseEntity<UserPaymentMethodDtoOut> response = controller.updatePaymentMethod("tkn", "u1", "m1", dtoIn);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dtoOut);
    }

    @Test
    void setDefault_returnsOk() {
        UserPaymentMethod updated = UserPaymentMethod.builder().id("m1").build();
        UserPaymentMethodDtoOut dtoOut = UserPaymentMethodDtoOut.builder().id("m1").build();
        when(useCase.setDefault("u1", "m1")).thenReturn(updated);
        when(mapper.toDto(updated)).thenReturn(dtoOut);

        ResponseEntity<UserPaymentMethodDtoOut> response = controller.setDefault("tkn", "u1", "m1");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dtoOut);
    }
}
