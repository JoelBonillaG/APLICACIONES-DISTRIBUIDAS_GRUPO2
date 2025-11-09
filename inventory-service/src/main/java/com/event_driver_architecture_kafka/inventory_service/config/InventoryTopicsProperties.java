package com.event_driver_architecture_kafka.inventory_service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "inventory.kafka.topics")
public class InventoryTopicsProperties {
    private String productCreated;
    private String productUpdated;
    private String productDeleted;
    private String stockCritical;
    private String orderCreated;
    private String orderCancelled;
}

