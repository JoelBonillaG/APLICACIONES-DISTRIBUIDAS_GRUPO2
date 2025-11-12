package com.event_driver_architecture_kafka.inventory_service.service;

import com.event_driver_architecture_kafka.common_domain.events.StockCriticalEvent;
import com.event_driver_architecture_kafka.common_domain.events.dto.StockCriticalDataDto;
import com.event_driver_architecture_kafka.inventory_service.entity.Product;
import com.event_driver_architecture_kafka.inventory_service.messaging.InventoryEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StockMonitor {

    private static final String SOURCE = "inventory-service";

    private final InventoryEventPublisher eventPublisher;

    public void checkAndPublish(Product product) {
        if (product.getStock() != null && product.getCriticalLevel() != null &&
                product.getStock() <= product.getCriticalLevel()) {
            StockCriticalDataDto payload = StockCriticalDataDto.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .currentStock(product.getStock())
                    .criticalLevel(product.getCriticalLevel())
                    .build();
            eventPublisher.publishStockCritical(new StockCriticalEvent(payload, SOURCE));
        }
    }
}

