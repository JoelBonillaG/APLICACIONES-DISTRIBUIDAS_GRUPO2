package com.event_driver_architecture_kafka.inventory_service.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductFilterCriteria {
    private String name;
    private Boolean active;
    private Integer minStock;
    private Integer maxStock;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
}

