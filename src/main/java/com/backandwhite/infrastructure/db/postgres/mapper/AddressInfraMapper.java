package com.backandwhite.infrastructure.db.postgres.mapper;

import com.backandwhite.domain.model.UserAddress;
import com.backandwhite.infrastructure.db.postgres.entity.UserAddressEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AddressInfraMapper {

    UserAddress toDomain(UserAddressEntity entity);

    UserAddressEntity toEntity(UserAddress domain);
}
