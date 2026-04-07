package com.backandwhite.api.mapper;

import com.backandwhite.api.dto.in.UserPaymentMethodDtoIn;
import com.backandwhite.api.dto.out.UserPaymentMethodDtoOut;
import com.backandwhite.domain.model.UserPaymentMethod;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaymentMethodApiMapper {

    UserPaymentMethodDtoOut toDto(UserPaymentMethod domain);

    UserPaymentMethod toDomain(UserPaymentMethodDtoIn dtoIn);
}
