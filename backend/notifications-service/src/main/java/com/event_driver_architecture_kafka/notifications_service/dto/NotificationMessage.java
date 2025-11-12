package com.event_driver_architecture_kafka.notifications_service.dto;

import com.event_driver_architecture_kafka.notifications_service.enums.NotificationType;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

@Value
@Builder
public class NotificationMessage {
    NotificationType type;
    String title;
    String content;
    LocalDateTime createdAt;
}

