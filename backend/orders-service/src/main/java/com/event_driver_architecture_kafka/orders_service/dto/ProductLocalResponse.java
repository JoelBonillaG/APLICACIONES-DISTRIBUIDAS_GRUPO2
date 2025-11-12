package com.event_driver_architecture_kafka.orders_service.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Value
@Builder
public class ProductLocalResponse {
    UUID id;
    String name;
    BigDecimal price;
    Integer stock;
    Boolean active;
    LocalDateTime updatedAt;
}

