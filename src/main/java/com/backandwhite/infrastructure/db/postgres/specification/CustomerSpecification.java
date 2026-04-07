package com.backandwhite.infrastructure.db.postgres.specification;

import com.backandwhite.infrastructure.db.postgres.entity.UserProfileEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.Map;

public final class CustomerSpecification {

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
                        cb.or(
                                cb.like(cb.lower(root.get("userId")), search),
                                cb.like(cb.lower(root.get("phone")), search),
                                cb.like(cb.lower(root.get("documentNumber")), search)));
            }

            if (filters.containsKey("userId")) {
                predicate = cb.and(predicate,
                        cb.equal(root.get("userId"), filters.get("userId").toString()));
            }

            return predicate;
        };
    }
}
