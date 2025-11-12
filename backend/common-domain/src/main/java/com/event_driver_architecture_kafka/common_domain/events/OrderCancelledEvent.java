package com.event_driver_architecture_kafka.common_domain.events;

import com.event_driver_architecture_kafka.common_domain.events.dto.OrderCancelledDataDto;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class OrderCancelledEvent extends BaseEvent<OrderCancelledDataDto> {

    public OrderCancelledEvent(OrderCancelledDataDto data, String source) {
        super(UUID.randomUUID(), OrderCancelledEvent.class.getSimpleName(), LocalDateTime.now(), source, data);
    }
}

