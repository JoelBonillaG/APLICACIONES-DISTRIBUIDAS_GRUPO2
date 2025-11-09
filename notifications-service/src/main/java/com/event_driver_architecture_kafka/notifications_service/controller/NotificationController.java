package com.event_driver_architecture_kafka.notifications_service.controller;

import com.event_driver_architecture_kafka.notifications_service.dto.NotificationMessage;
import com.event_driver_architecture_kafka.notifications_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public List<NotificationMessage> list() {
        return notificationService.getRecentNotifications();
    }
}

