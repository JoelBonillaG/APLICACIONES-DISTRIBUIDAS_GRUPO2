package com.event_driver_architecture_kafka.notifications_service.service;

import com.event_driver_architecture_kafka.common_domain.events.dto.OrderCancelledDataDto;
import com.event_driver_architecture_kafka.common_domain.events.dto.OrderCompletedDataDto;
import com.event_driver_architecture_kafka.common_domain.events.dto.OrderItemDto;
import com.event_driver_architecture_kafka.common_domain.events.dto.StockCriticalDataDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@Slf4j
@Service
public class NotificationTemplateService {

    public String buildStockCriticalSubject(StockCriticalDataDto data) {
        return "⚠️ Alerta: Stock Crítico - " + data.getProductName();
    }

    public String buildStockCriticalBody(StockCriticalDataDto data) {
        try {
            String template = loadTemplate("templates/stock-critical.html");
            
            int difference = data.getCriticalLevel() - data.getCurrentStock();
            
            return template
                    .replace("{{PRODUCT_ID}}", data.getProductId() != null ? data.getProductId().toString() : "N/A")
                    .replace("{{PRODUCT_NAME}}", data.getProductName() != null ? data.getProductName() : "Producto Desconocido")
                    .replace("{{CURRENT_STOCK}}", String.valueOf(data.getCurrentStock() != null ? data.getCurrentStock() : 0))
                    .replace("{{CRITICAL_LEVEL}}", String.valueOf(data.getCriticalLevel() != null ? data.getCriticalLevel() : 0))
                    .replace("{{DIFFERENCE}}", String.valueOf(difference > 0 ? difference : 0));
        } catch (Exception e) {
            log.error("Error al cargar template de stock crítico", e);
            return buildStockCriticalBodyFallback(data);
        }
    }

    public String buildOrderCompletedSubject(OrderCompletedDataDto data) {
        return "✅ Pedido Completado #" + formatOrderId(data.getOrderId());
    }

    public String buildOrderCompletedBody(OrderCompletedDataDto data) {
        try {
            String template = loadTemplate("templates/order-completed.html");
            
            LocalDateTime completedDateTime = data.getCompletedAt() != null 
                    ? data.getCompletedAt() 
                    : LocalDateTime.now();
            
            String completedAt = completedDateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            String completedTime = completedDateTime.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            
            String itemsTableRows = buildItemsTableRows(data.getItems());
            BigDecimal totalAmount = data.getTotalAmount() != null 
                    ? data.getTotalAmount() 
                    : calculateTotal(data.getItems());
            
            return template
                    .replace("{{ORDER_ID}}", formatOrderId(data.getOrderId()))
                    .replace("{{COMPLETED_AT}}", completedAt)
                    .replace("{{COMPLETED_TIME}}", completedTime)
                    .replace("{{ITEMS_TABLE_ROWS}}", itemsTableRows)
                    .replace("{{TOTAL_AMOUNT}}", formatCurrency(totalAmount));
        } catch (Exception e) {
            log.error("Error al cargar template de pedido completado", e);
            return buildOrderCompletedBodyFallback(data);
        }
    }

    public String buildOrderCancelledSubject(OrderCancelledDataDto data) {
        return "❌ Pedido Cancelado #" + formatOrderId(data.getOrderId());
    }

    public String buildOrderCancelledBody(OrderCancelledDataDto data) {
        try {
            String template = loadTemplate("templates/order-cancelled.html");
            
            String itemsTableRows = buildItemsTableRows(data.getItems());
            BigDecimal totalAmount = calculateTotal(data.getItems());
            
            // Obtener el motivo y escaparlo para HTML
            String reason = data.getReason();
            if (reason == null || reason.trim().isEmpty()) {
                reason = "No especificado";
            } else {
                reason = escapeHtml(reason);
            }
            
            log.debug("Construyendo cuerpo de notificación de pedido cancelado. OrderId: {}, Reason: {}", 
                    data.getOrderId(), reason);
            
            return template
                    .replace("{{ORDER_ID}}", formatOrderId(data.getOrderId()))
                    .replace("{{REASON}}", reason)
                    .replace("{{ITEMS_TABLE_ROWS}}", itemsTableRows)
                    .replace("{{TOTAL_AMOUNT}}", formatCurrency(totalAmount));
        } catch (Exception e) {
            log.error("Error al cargar template de pedido cancelado", e);
            return buildOrderCancelledBodyFallback(data);
        }
    }

    private String loadTemplate(String path) throws IOException {
        try {
            ClassPathResource resource = new ClassPathResource(path);
            InputStream inputStream = resource.getInputStream();
            return StreamUtils.copyToString(inputStream, StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("Error al cargar template desde: " + path, e);
            throw e;
        }
    }

    private String buildItemsTableRows(java.util.List<OrderItemDto> items) {
        if (items == null || items.isEmpty()) {
            return "<tr><td colspan='4' style='text-align: center; color: #64748b;'>No hay productos en este pedido</td></tr>";
        }
        
        return items.stream()
                .map(item -> {
                    BigDecimal price = item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO;
                    BigDecimal subtotal = price.multiply(BigDecimal.valueOf(item.getQuantity()));
                    String productName = item.getProductName() != null ? item.getProductName() : "Producto Desconocido";
                    
                    return String.format(
                        "<tr>" +
                        "<td class='product-name'>%s</td>" +
                        "<td class='quantity'>%d</td>" +
                        "<td class='price'>%s</td>" +
                        "<td class='price'>%s</td>" +
                        "</tr>",
                        escapeHtml(productName),
                        item.getQuantity() != null ? item.getQuantity() : 0,
                        formatCurrency(price),
                        formatCurrency(subtotal)
                    );
                })
                .collect(Collectors.joining());
    }

    private BigDecimal calculateTotal(java.util.List<OrderItemDto> items) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return items.stream()
                .map(item -> {
                    BigDecimal price = item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO;
                    int quantity = item.getQuantity() != null ? item.getQuantity() : 0;
                    return price.multiply(BigDecimal.valueOf(quantity));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String formatCurrency(BigDecimal amount) {
        if (amount == null) {
            return "$0.00";
        }
        // Formato: $1,234.56
        return String.format("$%,.2f", amount);
    }

    private String formatOrderId(java.util.UUID orderId) {
        if (orderId == null) {
            return "N/A";
        }
        return orderId.toString().substring(0, 8).toUpperCase();
    }

    private String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }

    // Métodos fallback en caso de error al cargar templates
    private String buildStockCriticalBodyFallback(StockCriticalDataDto data) {
        int difference = data.getCriticalLevel() - data.getCurrentStock();
        return String.format(
            "<h2>Alerta de Stock Crítico</h2>" +
            "<p>El producto <strong>%s</strong> (ID: %s) se encuentra con stock crítico.</p>" +
            "<ul>" +
            "<li>Stock actual: <strong>%d</strong> unidades</li>" +
            "<li>Nivel crítico: <strong>%d</strong> unidades</li>" +
            "<li>Diferencia: <strong>%d</strong> unidades por debajo</li>" +
            "</ul>" +
            "<p><strong>Acción requerida:</strong> Por favor, reponga existencias lo antes posible.</p>",
            data.getProductName(),
            data.getProductId(),
            data.getCurrentStock(),
            data.getCriticalLevel(),
            difference
        );
    }

    private String buildOrderCompletedBodyFallback(OrderCompletedDataDto data) {
        LocalDateTime completedDateTime = data.getCompletedAt() != null 
                ? data.getCompletedAt() 
                : LocalDateTime.now();
        String completedAt = completedDateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String completedTime = completedDateTime.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        
        String itemsList = data.getItems() != null 
                ? data.getItems().stream()
                    .map(item -> {
                        BigDecimal price = item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO;
                        BigDecimal subtotal = price.multiply(BigDecimal.valueOf(item.getQuantity() != null ? item.getQuantity() : 0));
                        return String.format(
                            "<li><strong>%s</strong> - Cantidad: %d - Precio unitario: %s - Subtotal: %s</li>",
                            item.getProductName() != null ? item.getProductName() : "Producto Desconocido",
                            item.getQuantity() != null ? item.getQuantity() : 0,
                            formatCurrency(price),
                            formatCurrency(subtotal)
                        );
                    })
                    .collect(Collectors.joining())
                : "<li>No hay productos en este pedido</li>";
        
        BigDecimal total = data.getTotalAmount() != null 
                ? data.getTotalAmount() 
                : calculateTotal(data.getItems());
        
        return String.format(
            "<h2>Pedido Completado</h2>" +
            "<p>El pedido <strong>%s</strong> fue completado correctamente.</p>" +
            "<p>Fecha de finalización: <strong>%s</strong></p>" +
            "<p>Hora de finalización: <strong>%s</strong></p>" +
            "<h3>Detalle de productos:</h3>" +
            "<ul>%s</ul>" +
            "<p><strong>Total del pedido:</strong> %s</p>",
            formatOrderId(data.getOrderId()),
            completedAt,
            completedTime,
            itemsList,
            formatCurrency(total)
        );
    }

    private String buildOrderCancelledBodyFallback(OrderCancelledDataDto data) {
        String itemsList = data.getItems() != null 
                ? data.getItems().stream()
                    .map(item -> {
                        BigDecimal price = item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO;
                        BigDecimal subtotal = price.multiply(BigDecimal.valueOf(item.getQuantity() != null ? item.getQuantity() : 0));
                        return String.format(
                            "<li><strong>%s</strong> - Cantidad: %d - Precio unitario: %s - Subtotal: %s</li>",
                            item.getProductName() != null ? item.getProductName() : "Producto Desconocido",
                            item.getQuantity() != null ? item.getQuantity() : 0,
                            formatCurrency(price),
                            formatCurrency(subtotal)
                        );
                    })
                    .collect(Collectors.joining())
                : "<li>No hay productos en este pedido</li>";
        
        BigDecimal total = calculateTotal(data.getItems());
        
        return String.format(
            "<h2>Pedido Cancelado</h2>" +
            "<p>El pedido <strong>%s</strong> fue cancelado.</p>" +
            "<p><strong>Motivo:</strong> %s</p>" +
            "<h3>Detalle de productos:</h3>" +
            "<ul>%s</ul>" +
            "<p><strong>Total del pedido:</strong> %s</p>",
            formatOrderId(data.getOrderId()),
            data.getReason() != null ? data.getReason() : "No especificado",
            itemsList,
            formatCurrency(total)
        );
    }
}

