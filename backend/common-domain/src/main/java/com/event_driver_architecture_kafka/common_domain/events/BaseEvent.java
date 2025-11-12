package com.event_driver_architecture_kafka.common_domain.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class BaseEvent<T> {

    private UUID eventId;
    private String eventType;
    private LocalDateTime timestamp;
    private String source;
    private T data;
}

