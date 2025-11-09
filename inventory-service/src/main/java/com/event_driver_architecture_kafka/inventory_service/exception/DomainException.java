package com.event_driver_architecture_kafka.inventory_service.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.Map;

@Getter
public class DomainException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;
    private final Map<String, Object> metadata;

    protected DomainException(String message, HttpStatus status, String errorCode, Map<String, Object> metadata) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
        this.metadata = metadata;
    }

    protected DomainException(String message, HttpStatus status, String errorCode) {
        this(message, status, errorCode, null);
    }
}

