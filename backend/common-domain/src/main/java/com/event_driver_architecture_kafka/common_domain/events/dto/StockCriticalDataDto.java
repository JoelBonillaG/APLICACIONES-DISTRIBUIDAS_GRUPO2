package com.event_driver_architecture_kafka.common_domain.events.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockCriticalDataDto {
    private UUID productId;
    private String productName;
    private Integer currentStock;
    private Integer criticalLevel;
}

