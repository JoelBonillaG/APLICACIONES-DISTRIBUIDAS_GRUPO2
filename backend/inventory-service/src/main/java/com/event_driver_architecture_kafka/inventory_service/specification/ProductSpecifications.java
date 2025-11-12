package com.event_driver_architecture_kafka.inventory_service.specification;

import com.event_driver_architecture_kafka.inventory_service.entity.Product;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;

public final class ProductSpecifications {

    private ProductSpecifications() {
    }

    public static Specification<Product> withFilters(String name, Boolean active,
                                                     Integer minStock, Integer maxStock,
                                                     BigDecimal minPrice, BigDecimal maxPrice) {
        return (root, query, builder) -> {
            var predicates = new ArrayList<Predicate>();

            if (name != null && !name.isBlank()) {
                predicates.add(builder.like(builder.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            }
            if (active != null) {
                predicates.add(builder.equal(root.get("active"), active));
            }
            if (minStock != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("stock"), minStock));
            }
            if (maxStock != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("stock"), maxStock));
            }
            if (minPrice != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("price"), maxPrice));
            }

            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}

