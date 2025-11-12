package com.event_driver_architecture_kafka.orders_service.service;

import com.event_driver_architecture_kafka.orders_service.dto.OrderItemRequest;
import com.event_driver_architecture_kafka.orders_service.entity.OrderItem;

import java.util.List;

public interface StockReconciliationService {

    void decreaseLocalStock(List<OrderItemRequest> items);

    void restoreLocalStock(List<OrderItem> items);
}

