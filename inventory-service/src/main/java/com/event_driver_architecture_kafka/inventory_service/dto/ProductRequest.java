package com.event_driver_architecture_kafka.inventory_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductRequest {

    @NotBlank(message = "El nombre es obligatorio.")
    private String name;

    @NotBlank(message = "La descripción es obligatoria.")
    private String description;

    @NotNull(message = "El precio es obligatorio.")
    @Positive(message = "El precio debe ser mayor a cero.")
    private BigDecimal price;

    @NotNull(message = "El stock debe proporcionarse.")
    @PositiveOrZero(message = "El stock no puede ser negativo.")
    private Integer stock;

    @NotNull(message = "El nivel crítico es obligatorio.")
    @Min(value = 0, message = "El nivel crítico no puede ser negativo.")
    private Integer criticalLevel;

    private Boolean active = Boolean.TRUE;
}

