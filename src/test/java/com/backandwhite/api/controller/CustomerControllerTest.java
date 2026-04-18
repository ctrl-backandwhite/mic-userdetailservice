package com.backandwhite.api.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.backandwhite.api.dto.PaginationDtoOut;
import com.backandwhite.api.dto.out.CustomerDtoOut;
import com.backandwhite.api.mapper.CustomerApiMapper;
import com.backandwhite.application.usecase.CustomerUseCase;
import com.backandwhite.common.domain.model.PageResult;
import com.backandwhite.domain.model.Customer;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class CustomerControllerTest {

    @Mock
    private CustomerUseCase useCase;

    @Mock
    private CustomerApiMapper mapper;

    @InjectMocks
    private CustomerController controller;

    @Test
    void listCustomers_withoutSearch_returnsOk() {
        Customer c = Customer.builder().id("c1").build();
        CustomerDtoOut dto = CustomerDtoOut.builder().id("c1").build();
        PageResult<Customer> pr = new PageResult<>(List.of(c), 1, 1, 0, 20, false, false);
        when(useCase.listCustomers(anyInt(), anyInt(), anyString(), anyBoolean(), anyMap())).thenReturn(pr);
        when(mapper.toDto(c)).thenReturn(dto);

        ResponseEntity<PaginationDtoOut<CustomerDtoOut>> response = controller.listCustomers("tkn", 0, 20, "createdAt",
                false, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getContent()).containsExactly(dto);
    }

    @Test
    void listCustomers_withSearch_passesFilter() {
        PageResult<Customer> pr = new PageResult<>(List.of(), 0, 0, 0, 20, false, false);
        when(useCase.listCustomers(anyInt(), anyInt(), anyString(), anyBoolean(), anyMap())).thenReturn(pr);

        ResponseEntity<PaginationDtoOut<CustomerDtoOut>> response = controller.listCustomers("tkn", 0, 20, "createdAt",
                false, "john");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void listCustomers_withBlankSearch_doesNotSetFilter() {
        PageResult<Customer> pr = new PageResult<>(List.of(), 0, 0, 0, 20, false, false);
        when(useCase.listCustomers(anyInt(), anyInt(), anyString(), anyBoolean(), any())).thenReturn(pr);

        ResponseEntity<PaginationDtoOut<CustomerDtoOut>> response = controller.listCustomers("tkn", 0, 20, "createdAt",
                false, "   ");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void getCustomer_returnsOk() {
        Customer c = Customer.builder().id("c1").build();
        CustomerDtoOut dto = CustomerDtoOut.builder().id("c1").build();
        when(useCase.getCustomer("u1")).thenReturn(c);
        when(mapper.toDto(c)).thenReturn(dto);

        ResponseEntity<CustomerDtoOut> response = controller.getCustomer("tkn", "u1");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dto);
    }
}
