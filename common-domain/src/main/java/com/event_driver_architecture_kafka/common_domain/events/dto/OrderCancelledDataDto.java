package com.event_driver_architecture_kafka.common_domain.events.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCancelledDataDto {
    private UUID orderId;
    private List<OrderItemDto> items;
    private String reason;
}

