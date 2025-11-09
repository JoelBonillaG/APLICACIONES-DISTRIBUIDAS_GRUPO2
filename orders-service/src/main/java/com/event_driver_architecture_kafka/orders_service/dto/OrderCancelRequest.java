package com.event_driver_architecture_kafka.orders_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OrderCancelRequest {

    @NotBlank(message = "Debe indicar el motivo de la cancelación.")
    private String reason;
}

