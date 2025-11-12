package com.event_driver_architecture_kafka.orders_service.specification;

import com.event_driver_architecture_kafka.orders_service.entity.Order;
import com.event_driver_architecture_kafka.orders_service.enums.OrderStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;

public final class OrderSpecifications {

    private OrderSpecifications() {
    }

    public static Specification<Order> withFilters(String customerName,
                                                   OrderStatus status,
                                                   LocalDateTime createdFrom,
                                                   LocalDateTime createdTo) {
        return (root, query, builder) -> {
            var predicates = new ArrayList<Predicate>();

            if (customerName != null && !customerName.isBlank()) {
                predicates.add(builder.like(builder.lower(root.get("customerName")), "%" + customerName.toLowerCase() + "%"));
            }
            if (status != null) {
                predicates.add(builder.equal(root.get("status"), status));
            }
            if (createdFrom != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("createdAt"), createdFrom));
            }
            if (createdTo != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("createdAt"), createdTo));
            }

            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}

