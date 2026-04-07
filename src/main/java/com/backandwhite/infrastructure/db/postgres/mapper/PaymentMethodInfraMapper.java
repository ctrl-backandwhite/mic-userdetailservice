package com.backandwhite.infrastructure.db.postgres.mapper;

import com.backandwhite.domain.model.UserPaymentMethod;
import com.backandwhite.infrastructure.db.postgres.entity.UserPaymentMethodEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaymentMethodInfraMapper {

    UserPaymentMethod toDomain(UserPaymentMethodEntity entity);

    UserPaymentMethodEntity toEntity(UserPaymentMethod domain);
}
