package com.event_driver_architecture_kafka.common_domain.events;

import com.event_driver_architecture_kafka.common_domain.events.dto.ProductDto;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class ProductUpdatedEvent extends BaseEvent<ProductDto> {

    public ProductUpdatedEvent(ProductDto data, String source) {
        super(UUID.randomUUID(), ProductUpdatedEvent.class.getSimpleName(), LocalDateTime.now(), source, data);
    }
}

