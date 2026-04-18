package com.backandwhite.api.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.backandwhite.api.dto.in.UserProfileDtoIn;
import com.backandwhite.api.dto.out.UserProfileDtoOut;
import com.backandwhite.domain.model.UserProfile;
import com.backandwhite.domain.valueobject.DocumentType;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class ProfileApiMapperTest {

    private final ProfileApiMapper mapper = Mappers.getMapper(ProfileApiMapper.class);

    @Test
    void toDto_nullInput_returnsNull() {
        assertThat(mapper.toDto(null)).isNull();
    }

    @Test
    void toDto_mapsAllFields() {
        UserProfile profile = UserProfile.builder().id("p1").userId("u1").firstName("John").lastName("Doe")
                .nickName("nick").email("a@b.com").phone("123").birthDate(LocalDate.of(1990, 1, 1))
                .documentType(DocumentType.DNI).documentNumber("X").avatarUrl("url").loyaltyPoints(10)
                .profileSynced(true).memberSince(Instant.EPOCH).createdAt(Instant.EPOCH).updatedAt(Instant.EPOCH)
                .build();

        UserProfileDtoOut dto = mapper.toDto(profile);

        assertThat(dto.getUserId()).isEqualTo("u1");
        assertThat(dto.getFirstName()).isEqualTo("John");
        assertThat(dto.getLoyaltyPoints()).isEqualTo(10);
        assertThat(dto.isProfileSynced()).isTrue();
    }

    @Test
    void toDomain_nullInput_returnsNull() {
        assertThat(mapper.toDomain(null)).isNull();
    }

    @Test
    void toDomain_normalizesEmailAndNickAndCapitalizesNames() {
        UserProfileDtoIn dto = UserProfileDtoIn.builder().firstName("john").lastName("DOE").nickName("JohnNick")
                .email("A@B.COM").phone("555").birthDate(LocalDate.of(1990, 1, 1)).documentType(DocumentType.DNI)
                .documentNumber("X").avatarUrl("url").build();

        UserProfile domain = mapper.toDomain(dto);

        assertThat(domain.getFirstName()).isEqualTo("John");
        assertThat(domain.getLastName()).isEqualTo("Doe");
        assertThat(domain.getEmail()).isEqualTo("a@b.com");
        assertThat(domain.getNickName()).isEqualTo("johnnick");
        assertThat(domain.getPhone()).isEqualTo("555");
    }

    @Test
    void toDomain_withNullFields_handlesGracefully() {
        UserProfileDtoIn dto = UserProfileDtoIn.builder().build();

        UserProfile domain = mapper.toDomain(dto);

        assertThat(domain.getFirstName()).isNull();
        assertThat(domain.getLastName()).isNull();
        assertThat(domain.getEmail()).isNull();
        assertThat(domain.getNickName()).isNull();
    }

    @Test
    void capitalize_withEmptyString_returnsEmpty() {
        assertThat(mapper.capitalize("")).isEqualTo("");
    }

    @Test
    void capitalize_withSingleChar_returnsUpper() {
        assertThat(mapper.capitalize("a")).isEqualTo("A");
    }

    @Test
    void capitalize_withNull_returnsNull() {
        assertThat(mapper.capitalize(null)).isNull();
    }

    @Test
    void mapToLowerCase_withNull_returnsNull() {
        assertThat(mapper.mapToLowerCase(null)).isNull();
    }

    @Test
    void mapToLowerCase_withValue_returnsLowered() {
        assertThat(mapper.mapToLowerCase("ABC")).isEqualTo("abc");
    }
}
