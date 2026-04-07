package com.backandwhite.api.controller;

import com.backandwhite.api.dto.PaginationDtoOut;
import com.backandwhite.api.dto.out.CustomerDtoOut;
import com.backandwhite.api.mapper.CustomerApiMapper;
import com.backandwhite.api.util.PageableUtils;
import com.backandwhite.application.usecase.CustomerUseCase;
import com.backandwhite.common.constants.AppConstants;
import com.backandwhite.common.security.annotation.NxAdmin;
import com.backandwhite.common.domain.model.PageResult;
import com.backandwhite.common.domain.model.PageResult;
import com.backandwhite.domain.model.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerUseCase customerUseCase;
    private final CustomerApiMapper mapper;

    @GetMapping
    public ResponseEntity<PaginationDtoOut<CustomerDtoOut>> listCustomers(
            @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "false") boolean ascending,
            @RequestParam(required = false) String search) {
        Map<String, Object> filters = new HashMap<>();
        if (search != null && !search.isBlank()) {
            filters.put("search", search);
        }
        PageResult<Customer> customers = customerUseCase.listCustomers(page, size, sortBy, ascending, filters);
        return ResponseEntity.ok(PageableUtils.toResponse(customers, mapper::toDto));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<CustomerDtoOut> getCustomer(
            @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
            @PathVariable String userId) {
        Customer customer = customerUseCase.getCustomer(userId);
        return ResponseEntity.ok(mapper.toDto(customer));
    }
}
