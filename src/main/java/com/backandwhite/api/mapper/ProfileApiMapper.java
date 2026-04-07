package com.backandwhite.api.mapper;

import com.backandwhite.api.dto.in.UserProfileDtoIn;
import com.backandwhite.api.dto.out.UserProfileDtoOut;
import com.backandwhite.domain.model.UserProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface ProfileApiMapper {


    UserProfileDtoOut toDto(UserProfile domain);

    @Mapping(target = "email", qualifiedByName = "mapToLowerCase")
    @Mapping(target = "nickName", qualifiedByName = "mapToLowerCase")
    @Mapping(target = "firstName", qualifiedByName = "capitalize")
    @Mapping(target = "lastName", qualifiedByName = "capitalize")
    UserProfile toDomain(UserProfileDtoIn dtoIn);


    @Named("mapToLowerCase")
    default String mapToLowerCase(String value) {

        return value != null ? value.toLowerCase() : null;
    }

    @Named("capitalize")
    default String capitalize(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return value.substring(0, 1).toUpperCase() + value.substring(1).toLowerCase();
    }
}
