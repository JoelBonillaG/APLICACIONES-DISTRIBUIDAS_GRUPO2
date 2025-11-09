package com.event_driver_architecture_kafka.common_domain.events;

import com.event_driver_architecture_kafka.common_domain.events.dto.OrderCompletedDataDto;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class OrderCompletedEvent extends BaseEvent<OrderCompletedDataDto> {

    public OrderCompletedEvent(OrderCompletedDataDto data, String source) {
        super(UUID.randomUUID(), OrderCompletedEvent.class.getSimpleName(), LocalDateTime.now(), source, data);
    }
}

