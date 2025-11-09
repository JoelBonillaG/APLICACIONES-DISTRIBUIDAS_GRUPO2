package com.event_driver_architecture_kafka.orders_service.dto;

import com.event_driver_architecture_kafka.orders_service.enums.OrderStatus;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class OrderResponse {
    UUID id;
    String customerName;
    OrderStatus status;
    BigDecimal totalAmount;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
    LocalDateTime completedAt;
    String cancellationReason;
    List<OrderItemResponse> items;
}

