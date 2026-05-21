package com.backandwhite.infrastructure.db.postgres.specification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.backandwhite.infrastructure.db.postgres.entity.UserProfileEntity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.springframework.data.jpa.domain.Specification;

class CustomerSpecificationTest {

    @SuppressWarnings("unchecked")
    private Predicate exec(Map<String, Object> filters) {
        Specification<UserProfileEntity> spec = CustomerSpecification.fromFilters(filters);
        Root<UserProfileEntity> root = mock(Root.class, Answers.RETURNS_DEEP_STUBS);
        CriteriaQuery<?> query = mock(CriteriaQuery.class, Answers.RETURNS_DEEP_STUBS);
        CriteriaBuilder cb = mock(CriteriaBuilder.class, Answers.RETURNS_DEEP_STUBS);
        return spec.toPredicate(root, query, cb);
    }

    @Test
    void nullFilters_returnsConjunction() {
        assertThat(exec(null)).isNotNull();
    }

    @Test
    void emptyFilters_returnsConjunction() {
        assertThat(exec(new HashMap<>())).isNotNull();
    }

    @Test
    void searchOnly() {
        assertThat(exec(Map.of("search", "Ada"))).isNotNull();
    }

    @Test
    void userIdOnly() {
        assertThat(exec(Map.of("userId", "u1"))).isNotNull();
    }

    @Test
    void searchAndUserId() {
        assertThat(exec(Map.of("search", "ada", "userId", "u1"))).isNotNull();
    }

    @Test
    void unknownKey_returnsConjunction() {
        assertThat(exec(Map.of("unknown", "value"))).isNotNull();
    }
}
