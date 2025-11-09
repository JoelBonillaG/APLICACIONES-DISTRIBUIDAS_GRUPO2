package com.event_driver_architecture_kafka.common_domain.events;

import com.event_driver_architecture_kafka.common_domain.events.dto.OrderCreatedDataDto;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class OrderCreatedEvent extends BaseEvent<OrderCreatedDataDto> {

    public OrderCreatedEvent(OrderCreatedDataDto data, String source) {
        super(UUID.randomUUID(), OrderCreatedEvent.class.getSimpleName(), LocalDateTime.now(), source, data);
    }
}

