package com.event_driver_architecture_kafka.common_domain.events;

import com.event_driver_architecture_kafka.common_domain.events.dto.ProductDto;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class ProductCreatedEvent extends BaseEvent<ProductDto> {

    public ProductCreatedEvent(ProductDto data, String source) {
        super(UUID.randomUUID(), ProductCreatedEvent.class.getSimpleName(), LocalDateTime.now(), source, data);
    }
}

