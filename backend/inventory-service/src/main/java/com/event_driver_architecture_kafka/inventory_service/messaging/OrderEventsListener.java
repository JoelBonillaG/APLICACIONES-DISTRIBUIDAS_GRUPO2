package com.event_driver_architecture_kafka.inventory_service.messaging;

import com.event_driver_architecture_kafka.common_domain.events.OrderCancelledEvent;
import com.event_driver_architecture_kafka.common_domain.events.OrderCreatedEvent;
import com.event_driver_architecture_kafka.common_domain.events.ProductUpdatedEvent;
import com.event_driver_architecture_kafka.inventory_service.entity.Product;
import com.event_driver_architecture_kafka.inventory_service.exception.ResourceNotFoundException;
import com.event_driver_architecture_kafka.inventory_service.mapper.ProductMapper;
import com.event_driver_architecture_kafka.inventory_service.repository.ProductRepository;
import com.event_driver_architecture_kafka.inventory_service.service.StockMonitor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventsListener {

    private static final String SOURCE = "inventory-service";

    private final ProductRepository productRepository;
    private final InventoryEventPublisher eventPublisher;
    private final ProductMapper productMapper;
    private final StockMonitor stockMonitor;
    @KafkaListener(
            topics = "${inventory.kafka.topics.order-created}",
            groupId = "${KAFKA_CONSUMER_GROUP_INVENTORY}"
    )
    @Transactional
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.debug("Procesando OrderCreatedEvent {}", event.getEventId());
        event.getData().getItems().forEach(item -> adjustStock(item.getProductId(), -item.getQuantity()));
    }

    @KafkaListener(
            topics = "${inventory.kafka.topics.order-cancelled}",
            groupId = "${KAFKA_CONSUMER_GROUP_INVENTORY}"
    )
    @Transactional
    public void handleOrderCancelled(OrderCancelledEvent event) {
        log.debug("Procesando OrderCancelledEvent {}", event.getEventId());
        event.getData().getItems().forEach(item -> adjustStock(item.getProductId(), item.getQuantity()));
    }

    private void adjustStock(java.util.UUID productId, int quantityDelta) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el producto relacionado al pedido."));
        int current = product.getStock() != null ? product.getStock() : 0;
        int updated = current + quantityDelta;
        if (updated < 0) {
            log.warn("El stock del producto {} quedaría negativo. Ajustando a cero.", productId);
            updated = 0;
        }
        product.setStock(updated);
        productRepository.save(product);

        var payload = productMapper.toEvent(product);
        eventPublisher.publishProductUpdated(new ProductUpdatedEvent(payload, SOURCE));
        stockMonitor.checkAndPublish(product);
    }
}

