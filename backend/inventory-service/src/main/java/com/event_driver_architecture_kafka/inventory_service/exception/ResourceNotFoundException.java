package com.event_driver_architecture_kafka.inventory_service.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends DomainException {

    public ResourceNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND, "recurso_no_encontrado");
    }
}

