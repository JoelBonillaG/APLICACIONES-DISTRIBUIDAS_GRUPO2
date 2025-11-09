package com.event_driver_architecture_kafka.inventory_service.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Value
@Builder
public class ProductResponse {
    UUID id;
    String name;
    String description;
    BigDecimal price;
    Integer stock;
    Integer criticalLevel;
    Boolean active;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}

