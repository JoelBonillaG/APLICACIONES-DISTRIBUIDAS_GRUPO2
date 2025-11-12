package com.event_driver_architecture_kafka.inventory_service.exception;

import org.springframework.http.HttpStatus;

public class BusinessRuleException extends DomainException {

    public BusinessRuleException(String message) {
        super(message, HttpStatus.BAD_REQUEST, "regla_negocio_invalida");
    }
}

