package com.event_driver_architecture_kafka.common_domain.events;

import com.event_driver_architecture_kafka.common_domain.events.dto.StockCriticalDataDto;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class StockCriticalEvent extends BaseEvent<StockCriticalDataDto> {

    public StockCriticalEvent(StockCriticalDataDto data, String source) {
        super(UUID.randomUUID(), StockCriticalEvent.class.getSimpleName(), LocalDateTime.now(), source, data);
    }
}

