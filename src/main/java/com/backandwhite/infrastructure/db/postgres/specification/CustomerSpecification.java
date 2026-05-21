package com.backandwhite.infrastructure.db.postgres.specification;

import com.backandwhite.infrastructure.db.postgres.entity.UserProfileEntity;
import jakarta.persistence.criteria.Predicate;
import java.util.Map;
import org.springframework.data.jpa.domain.Specification;

public final class CustomerSpecification {

    private static final String FIELD_USER_ID = "userId";

    private CustomerSpecification() {
    }

    public static Specification<UserProfileEntity> fromFilters(Map<String, Object> filters) {
        return (root, query, cb) -> {
            Predicate predicate = cb.conjunction();

            if (filters == null || filters.isEmpty()) {
                return predicate;
            }

            if (filters.containsKey("search")) {
                String search = "%" + filters.get("search").toString().toLowerCase() + "%";
                predicate = cb.and(predicate,
                        cb.or(cb.like(cb.lower(root.get(FIELD_USER_ID)), search),
                                cb.like(cb.lower(root.get("phone")), search),
                                cb.like(cb.lower(root.get("documentNumber")), search)));
            }

            if (filters.containsKey(FIELD_USER_ID)) {
                predicate = cb.and(predicate, cb.equal(root.get(FIELD_USER_ID), filters.get(FIELD_USER_ID).toString()));
            }

            return predicate;
        };
    }
}
