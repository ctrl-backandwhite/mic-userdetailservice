package com.backandwhite.api.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.backandwhite.api.dto.out.CustomerDtoOut;
import com.backandwhite.domain.model.Customer;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class CustomerApiMapperTest {

    private final CustomerApiMapper mapper = Mappers.getMapper(CustomerApiMapper.class);

    @Test
    void toDto_nullInput_returnsNull() {
        assertThat(mapper.toDto(null)).isNull();
    }

    @Test
    void toDto_mapsAllFields() {
        Customer customer = Customer.builder().id("c1").userId("u1").phone("111").birthDate(LocalDate.of(1990, 1, 1))
                .avatarUrl("av").loyaltyPoints(20).memberSince(Instant.EPOCH).totalOrders(3)
                .totalSpent(new BigDecimal("45.00")).lastOrderDate(Instant.EPOCH).createdAt(Instant.EPOCH)
                .updatedAt(Instant.EPOCH).build();

        CustomerDtoOut dto = mapper.toDto(customer);

        assertThat(dto.getUserId()).isEqualTo("u1");
        assertThat(dto.getLoyaltyPoints()).isEqualTo(20);
        assertThat(dto.getTotalSpent()).isEqualByComparingTo("45.00");
    }
}
