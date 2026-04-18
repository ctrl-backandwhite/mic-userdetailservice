package com.backandwhite.api.util;

import static org.assertj.core.api.Assertions.assertThat;

import com.backandwhite.api.dto.PaginationDtoOut;
import java.util.List;
import org.junit.jupiter.api.Test;

class PaginationMapperTest {

    @Test
    void map_convertsContentAndPreservesMetadata() {
        PaginationDtoOut<Integer> source = PaginationDtoOut.<Integer>builder().content(List.of(1, 2, 3))
                .totalElements(3).totalPages(1).currentPage(0).pageSize(10).hasNext(false).hasPrevious(false).build();

        PaginationDtoOut<String> mapped = PaginationMapper.map(source, String::valueOf);

        assertThat(mapped.getContent()).containsExactly("1", "2", "3");
        assertThat(mapped.getTotalElements()).isEqualTo(3);
        assertThat(mapped.getTotalPages()).isEqualTo(1);
        assertThat(mapped.getCurrentPage()).isZero();
        assertThat(mapped.getPageSize()).isEqualTo(10);
        assertThat(mapped.isHasNext()).isFalse();
        assertThat(mapped.isHasPrevious()).isFalse();
    }
}
