package com.event_driver_architecture_kafka.notifications_service.service;

import com.event_driver_architecture_kafka.common_domain.events.dto.OrderCancelledDataDto;
import com.event_driver_architecture_kafka.common_domain.events.dto.OrderCompletedDataDto;
import com.event_driver_architecture_kafka.common_domain.events.dto.OrderItemDto;
import com.event_driver_architecture_kafka.common_domain.events.dto.StockCriticalDataDto;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class NotificationTemplateService {

    public String buildStockCriticalSubject(StockCriticalDataDto data) {
        return "Alerta: stock crítico para " + data.getProductName();
    }

    public String buildStockCriticalBody(StockCriticalDataDto data) {
        return """
                <h2>Alerta de Stock Crítico</h2>
                <p>El producto <strong>%s</strong> se encuentra con stock crítico.</p>
                <ul>
                    <li>Stock actual: <strong>%d</strong></li>
                    <li>Nivel crítico configurado: <strong>%d</strong></li>
                </ul>
                <p>Por favor reponga existencias lo antes posible.</p>
                """.formatted(data.getProductName(), data.getCurrentStock(), data.getCriticalLevel());
    }

    public String buildOrderCompletedSubject(OrderCompletedDataDto data) {
        return "Pedido completado #" + data.getOrderId();
    }

    public String buildOrderCompletedBody(OrderCompletedDataDto data) {
        return """
                <h2>Pedido Completado</h2>
                <p>El pedido <strong>%s</strong> fue completado correctamente.</p>
                <p>Fecha de finalización: <strong>%s</strong></p>
                """.formatted(data.getOrderId(), data.getCompletedAt());
    }

    public String buildOrderCancelledSubject(OrderCancelledDataDto data) {
        return "Pedido cancelado #" + data.getOrderId();
    }

    public String buildOrderCancelledBody(OrderCancelledDataDto data) {
        String itemsList = data.getItems().stream()
                .map(this::formatItem)
                .collect(Collectors.joining(""));
        return """
                <h2>Pedido Cancelado</h2>
                <p>El pedido <strong>%s</strong> fue cancelado.</p>
                <p>Motivo: <strong>%s</strong></p>
                <p>Detalle de productos:</p>
                <ul>%s</ul>
                """.formatted(data.getOrderId(), data.getReason(), itemsList);
    }

    private String formatItem(OrderItemDto item) {
        String price = item.getPrice() != null
                ? item.getPrice().setScale(2, java.math.RoundingMode.HALF_UP).toPlainString()
                : "N/D";
        return "<li>" + item.getProductName() + " - Cantidad: " + item.getQuantity() + " - Precio: " + price + "</li>";
    }
}

