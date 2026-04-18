package com.backandwhite.infrastructure.db.postgres.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.backandwhite.common.domain.valueobject.Money;
import com.backandwhite.domain.model.UserProfile;
import com.backandwhite.domain.valueobject.DocumentType;
import com.backandwhite.infrastructure.db.postgres.entity.UserProfileEntity;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class ProfileInfraMapperTest {

    private final ProfileInfraMapper mapper = Mappers.getMapper(ProfileInfraMapper.class);

    @Test
    void toDomain_null_returnsNull() {
        assertThat(mapper.toDomain(null)).isNull();
    }

    @Test
    void toEntity_null_returnsNull() {
        assertThat(mapper.toEntity(null)).isNull();
    }

    @Test
    void toDomain_mapsFields() {
        UserProfileEntity entity = UserProfileEntity.builder().id("p1").userId("u1").firstName("John").lastName("Doe")
                .email("a@b.com").phone("123").birthDate(LocalDate.of(1990, 1, 1)).documentType(DocumentType.DNI)
                .documentNumber("X").avatarUrl("url").loyaltyPoints(7).totalOrders(2)
                .totalSpent(Money.of(new BigDecimal("10.00"))).memberSince(Instant.EPOCH).profileSynced(true).build();

        UserProfile domain = mapper.toDomain(entity);

        assertThat(domain.getId()).isEqualTo("p1");
        assertThat(domain.getUserId()).isEqualTo("u1");
        assertThat(domain.getDocumentType()).isEqualTo(DocumentType.DNI);
        assertThat(domain.isProfileSynced()).isTrue();
    }

    @Test
    void toEntity_mapsFields() {
        UserProfile domain = UserProfile.builder().id("p1").userId("u1").firstName("John").email("a@b.com")
                .loyaltyPoints(3).totalOrders(1).totalSpent(Money.of(new BigDecimal("5.00"))).profileSynced(true)
                .memberSince(Instant.EPOCH).build();

        UserProfileEntity entity = mapper.toEntity(domain);

        assertThat(entity.getId()).isEqualTo("p1");
        assertThat(entity.getUserId()).isEqualTo("u1");
        assertThat(entity.getLoyaltyPoints()).isEqualTo(3);
        assertThat(entity.isProfileSynced()).isTrue();
    }
}
