package com.event_driver_architecture_kafka.inventory_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductUpdateRequest {

    private String name;
    private String description;

    @Positive(message = "El precio debe ser mayor a cero.")
    private BigDecimal price;

    @PositiveOrZero(message = "El stock no puede ser negativo.")
    private Integer stock;

    @Min(value = 0, message = "El nivel crítico no puede ser negativo.")
    private Integer criticalLevel;

    private Boolean active;
}

