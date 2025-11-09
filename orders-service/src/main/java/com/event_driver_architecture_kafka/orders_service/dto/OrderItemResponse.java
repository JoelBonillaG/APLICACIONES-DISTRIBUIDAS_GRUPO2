package com.event_driver_architecture_kafka.orders_service.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.UUID;

@Value
@Builder
public class OrderItemResponse {
    UUID id;
    UUID productId;
    String productName;
    BigDecimal price;
    Integer quantity;
}

