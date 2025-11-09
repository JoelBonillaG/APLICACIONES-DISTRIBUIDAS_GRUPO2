package com.event_driver_architecture_kafka.notifications_service.service;

import com.event_driver_architecture_kafka.notifications_service.dto.NotificationMessage;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

@Service
public class InMemoryNotificationLogService implements NotificationLogService {

    private static final int MAX_ENTRIES = 100;
    private final LinkedList<NotificationMessage> messages = new LinkedList<>();

    @Override
    public synchronized void record(NotificationMessage message) {
        messages.addFirst(message);
        while (messages.size() > MAX_ENTRIES) {
            messages.removeLast();
        }
    }

    @Override
    public synchronized List<NotificationMessage> getAll() {
        return Collections.unmodifiableList(List.copyOf(messages));
    }
}

