package com.event_driver_architecture_kafka.notifications_service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "notifications.kafka.topics")
public class NotificationsTopicsProperties {
    private String stockCritical;
    private String orderCompleted;
    private String orderCancelled;
}

