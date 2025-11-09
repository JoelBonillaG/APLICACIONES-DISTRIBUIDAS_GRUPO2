package com.event_driver_architecture_kafka.orders_service.messaging;

import com.event_driver_architecture_kafka.common_domain.events.BaseEvent;
import com.event_driver_architecture_kafka.common_domain.events.OrderCancelledEvent;
import com.event_driver_architecture_kafka.common_domain.events.OrderCompletedEvent;
import com.event_driver_architecture_kafka.common_domain.events.OrderCreatedEvent;
import com.event_driver_architecture_kafka.orders_service.config.OrdersTopicsProperties;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrdersEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(OrdersEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final OrdersTopicsProperties topics;

    public void publishOrderCreated(OrderCreatedEvent event) {
        publish(topics.getOrderCreated(), event);
    }

    public void publishOrderCompleted(OrderCompletedEvent event) {
        publish(topics.getOrderCompleted(), event);
    }

    public void publishOrderCancelled(OrderCancelledEvent event) {
        publish(topics.getOrderCancelled(), event);
    }

    private void publish(String topic, BaseEvent<?> event) {
        kafkaTemplate.send(topic, event.getEventId().toString(), event);
        log.debug("Evento enviado a Kafka. topic={}, type={}, id={}", topic, event.getEventType(), event.getEventId());
    }
}

