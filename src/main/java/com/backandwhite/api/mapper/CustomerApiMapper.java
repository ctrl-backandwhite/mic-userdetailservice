package com.backandwhite.api.mapper;

import com.backandwhite.api.dto.out.CustomerDtoOut;
import com.backandwhite.domain.model.Customer;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CustomerApiMapper {

    CustomerDtoOut toDto(Customer domain);
}
