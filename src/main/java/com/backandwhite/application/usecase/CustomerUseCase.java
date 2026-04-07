package com.backandwhite.application.usecase;

import com.backandwhite.common.domain.model.PageResult;
import com.backandwhite.domain.model.Customer;

import java.util.Map;

public interface CustomerUseCase {

    PageResult<Customer> listCustomers(int page, int size, String sortBy, boolean ascending,
            Map<String, Object> filters);

    Customer getCustomer(String userId);
}
