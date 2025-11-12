package com.event_driver_architecture_kafka.notifications_service.service;

import com.event_driver_architecture_kafka.notifications_service.dto.NotificationMessage;

import java.util.List;

public interface NotificationLogService {

    void record(NotificationMessage message);

    List<NotificationMessage> getAll();
}

