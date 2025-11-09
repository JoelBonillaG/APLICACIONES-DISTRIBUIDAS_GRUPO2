package com.event_driver_architecture_kafka.orders_service.messaging;

import com.event_driver_architecture_kafka.common_domain.events.ProductCreatedEvent;
import com.event_driver_architecture_kafka.common_domain.events.ProductDeletedEvent;
import com.event_driver_architecture_kafka.common_domain.events.ProductUpdatedEvent;
import com.event_driver_architecture_kafka.common_domain.events.dto.ProductDto;
import com.event_driver_architecture_kafka.orders_service.entity.ProductLocal;
import com.event_driver_architecture_kafka.orders_service.repository.ProductLocalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductEventsListener {

    private final ProductLocalRepository productLocalRepository;

    @KafkaListener(
            topics = "${orders.kafka.topics.product-created}",
            groupId = "${KAFKA_CONSUMER_GROUP_ORDERS}"
    )
    @Transactional
    public void handleProductCreated(ProductCreatedEvent event) {
        log.debug("Recibido ProductCreatedEvent {}", event.getEventId());
        ProductDto data = event.getData();
        upsertProduct(data);
    }

    @KafkaListener(
            topics = "${orders.kafka.topics.product-updated}",
            groupId = "${KAFKA_CONSUMER_GROUP_ORDERS}"
    )
    @Transactional
    public void handleProductUpdated(ProductUpdatedEvent event) {
        log.debug("Recibido ProductUpdatedEvent {}", event.getEventId());
        ProductDto data = event.getData();
        upsertProduct(data);
    }

    @KafkaListener(
            topics = "${orders.kafka.topics.product-deleted}",
            groupId = "${KAFKA_CONSUMER_GROUP_ORDERS}"
    )
    @Transactional
    public void handleProductDeleted(ProductDeletedEvent event) {
        log.debug("Recibido ProductDeletedEvent {}", event.getEventId());
        ProductDto data = event.getData();
        Optional<ProductLocal> existing = productLocalRepository.findById(data.getId());
        ProductLocal product = existing.orElseGet(ProductLocal::new);
        product.setId(data.getId());
        product.setName(data.getName());
        product.setActive(Boolean.FALSE);
        if (product.getPrice() == null) {
            product.setPrice(data.getPrice());
        }
        if (product.getStock() == null) {
            product.setStock(0);
        }
        productLocalRepository.save(product);
    }

    private void upsertProduct(ProductDto data) {
        ProductLocal product = productLocalRepository.findById(data.getId())
                .orElseGet(() -> new ProductLocal().setId(data.getId()));
        product.setName(data.getName());
        if (data.getPrice() != null) {
            product.setPrice(data.getPrice());
        } else if (product.getPrice() == null) {
            product.setPrice(java.math.BigDecimal.ZERO);
        }
        if (data.getStock() != null) {
            product.setStock(data.getStock());
        } else if (product.getStock() == null) {
            product.setStock(0);
        }
        product.setActive(data.getActive() != null ? data.getActive() : Boolean.TRUE);
        productLocalRepository.save(product);
    }
}

