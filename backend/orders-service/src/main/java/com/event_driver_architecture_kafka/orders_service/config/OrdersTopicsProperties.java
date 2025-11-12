package com.event_driver_architecture_kafka.orders_service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "orders.kafka.topics")
public class OrdersTopicsProperties {
    private String productCreated;
    private String productUpdated;
    private String productDeleted;
    private String orderCreated;
    private String orderCompleted;
    private String orderCancelled;
}

