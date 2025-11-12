package com.event_driver_architecture_kafka.notifications_service.service;

import com.event_driver_architecture_kafka.common_domain.events.OrderCancelledEvent;
import com.event_driver_architecture_kafka.common_domain.events.OrderCompletedEvent;
import com.event_driver_architecture_kafka.common_domain.events.StockCriticalEvent;
import com.event_driver_architecture_kafka.notifications_service.dto.NotificationMessage;
import com.event_driver_architecture_kafka.notifications_service.enums.NotificationType;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final EmailSenderService emailSenderService;
    private final NotificationTemplateService templateService;
    private final NotificationLogService logService;

    @Value("${notifications.mail.default-recipient:}")
    private String defaultRecipient;

    public void processStockCritical(StockCriticalEvent event) {
        var data = event.getData();
        String subject = templateService.buildStockCriticalSubject(data);
        String body = templateService.buildStockCriticalBody(data);
        sendEmailIfConfigured(subject, body);
        logService.record(NotificationMessage.builder()
                .type(NotificationType.STOCK_CRITICAL)
                .title(subject)
                .content(body)
                .createdAt(LocalDateTime.now())
                .build());
    }

    public void processOrderCompleted(OrderCompletedEvent event) {
        var data = event.getData();
        String subject = templateService.buildOrderCompletedSubject(data);
        String body = templateService.buildOrderCompletedBody(data);
        sendEmailIfConfigured(subject, body);
        logService.record(NotificationMessage.builder()
                .type(NotificationType.ORDER_COMPLETED)
                .title(subject)
                .content(body)
                .createdAt(LocalDateTime.now())
                .build());
    }

    public void processOrderCancelled(OrderCancelledEvent event) {
        var data = event.getData();
        // Log para verificar que el motivo esté llegando
        if (data != null) {
            System.out.println("DEBUG - OrderCancelledDataDto recibido:");
            System.out.println("  - OrderId: " + data.getOrderId());
            System.out.println("  - Reason: " + data.getReason());
            System.out.println("  - Items: " + (data.getItems() != null ? data.getItems().size() : "null"));
        }
        String subject = templateService.buildOrderCancelledSubject(data);
        String body = templateService.buildOrderCancelledBody(data);
        sendEmailIfConfigured(subject, body);
        logService.record(NotificationMessage.builder()
                .type(NotificationType.ORDER_CANCELLED)
                .title(subject)
                .content(body)
                .createdAt(LocalDateTime.now())
                .build());
    }

    public java.util.List<NotificationMessage> getRecentNotifications() {
        return logService.getAll();
    }

    private void sendEmailIfConfigured(String subject, String body) {
        if (StringUtils.hasText(defaultRecipient)) {
            emailSenderService.sendEmail(defaultRecipient, subject, body);
        }
    }
}

