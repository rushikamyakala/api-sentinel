package com.apisentinel.repository.specification;

import com.apisentinel.entity.Api;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import com.apisentinel.enums.ApiStatus;
import com.apisentinel.enums.HttpMethodType;

import java.util.ArrayList;
import java.util.List;

public class ApiSpecification {

    public static Specification<Api> filter(
            String name,
            String status,
            String method
    ) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (name != null && !name.isBlank()) {
                predicates.add(
                        cb.like(
                                cb.lower(root.get("name")),
                                "%" + name.toLowerCase() + "%"
                        )
                );
            }

            if (status != null && !status.isBlank()) {
                predicates.add(
                        cb.equal(root.get("lastStatus"), ApiStatus.valueOf(status.toUpperCase()))
                );
            }

            if (method != null && !method.isBlank()) {
                predicates.add(
                        cb.equal(root.get("method"), HttpMethodType.valueOf(method.toUpperCase()))
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}