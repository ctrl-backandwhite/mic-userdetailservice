package com.backandwhite.api.mapper;

import com.backandwhite.api.dto.in.UserAddressDtoIn;
import com.backandwhite.api.dto.out.UserAddressDtoOut;
import com.backandwhite.domain.model.UserAddress;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AddressApiMapper {

    UserAddressDtoOut toDto(UserAddress domain);

    UserAddress toDomain(UserAddressDtoIn dtoIn);
}
