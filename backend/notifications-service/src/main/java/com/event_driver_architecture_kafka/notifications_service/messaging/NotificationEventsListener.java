package com.event_driver_architecture_kafka.notifications_service.messaging;

import com.event_driver_architecture_kafka.common_domain.events.OrderCancelledEvent;
import com.event_driver_architecture_kafka.common_domain.events.OrderCompletedEvent;
import com.event_driver_architecture_kafka.common_domain.events.StockCriticalEvent;
import com.event_driver_architecture_kafka.notifications_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventsListener {

    private final NotificationService notificationService;

    @KafkaListener(
            topics = "${notifications.kafka.topics.stock-critical}",
            groupId = "${KAFKA_CONSUMER_GROUP_NOTIFICATIONS}"
    )
    public void onStockCritical(StockCriticalEvent event) {
        log.debug("Recibido StockCriticalEvent {}", event.getEventId());
        notificationService.processStockCritical(event);
    }

    @KafkaListener(
            topics = "${notifications.kafka.topics.order-completed}",
            groupId = "${KAFKA_CONSUMER_GROUP_NOTIFICATIONS}"
    )
    public void onOrderCompleted(OrderCompletedEvent event) {
        log.debug("Recibido OrderCompletedEvent {}", event.getEventId());
        notificationService.processOrderCompleted(event);
    }

    @KafkaListener(
            topics = "${notifications.kafka.topics.order-cancelled}",
            groupId = "${KAFKA_CONSUMER_GROUP_NOTIFICATIONS}"
    )
    public void onOrderCancelled(OrderCancelledEvent event) {
        log.debug("Recibido OrderCancelledEvent {}", event.getEventId());
        notificationService.processOrderCancelled(event);
    }
}

