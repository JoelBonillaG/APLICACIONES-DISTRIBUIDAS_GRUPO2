package com.event_driver_architecture_kafka.common_domain.events.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCompletedDataDto {
    private UUID orderId;
    private LocalDateTime completedAt;
    private List<OrderItemDto> items;
    private BigDecimal totalAmount;
}

