package com.event_driver_architecture_kafka.inventory_service.messaging;

import com.event_driver_architecture_kafka.common_domain.events.BaseEvent;
import com.event_driver_architecture_kafka.common_domain.events.ProductCreatedEvent;
import com.event_driver_architecture_kafka.common_domain.events.ProductDeletedEvent;
import com.event_driver_architecture_kafka.common_domain.events.ProductUpdatedEvent;
import com.event_driver_architecture_kafka.common_domain.events.StockCriticalEvent;
import com.event_driver_architecture_kafka.inventory_service.config.InventoryTopicsProperties;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(InventoryEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final InventoryTopicsProperties topics;

    public void publishProductCreated(ProductCreatedEvent event) {
        publish(topics.getProductCreated(), event);
    }

    public void publishProductUpdated(ProductUpdatedEvent event) {
        publish(topics.getProductUpdated(), event);
    }

    public void publishProductDeleted(ProductDeletedEvent event) {
        publish(topics.getProductDeleted(), event);
    }

    public void publishStockCritical(StockCriticalEvent event) {
        publish(topics.getStockCritical(), event);
    }

    private void publish(String topic, BaseEvent<?> event) {
        kafkaTemplate.send(topic, event.getEventId().toString(), event);
        log.debug("Evento enviado a Kafka. topic={}, type={}, id={}", topic, event.getEventType(), event.getEventId());
    }
}

