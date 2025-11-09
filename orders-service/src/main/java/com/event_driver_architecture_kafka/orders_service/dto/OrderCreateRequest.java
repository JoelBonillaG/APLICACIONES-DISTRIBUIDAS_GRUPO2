package com.event_driver_architecture_kafka.orders_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class OrderCreateRequest {

    @NotBlank(message = "El nombre del cliente es obligatorio.")
    private String customerName;

    @NotEmpty(message = "Debe agregar al menos un producto al pedido.")
    @Valid
    private List<OrderItemRequest> items;
}

