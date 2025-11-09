package com.event_driver_architecture_kafka.orders_service.service;

import com.event_driver_architecture_kafka.orders_service.dto.OrderCancelRequest;
import com.event_driver_architecture_kafka.orders_service.dto.OrderCreateRequest;
import com.event_driver_architecture_kafka.orders_service.dto.OrderFilterCriteria;
import com.event_driver_architecture_kafka.orders_service.dto.OrderResponse;

import java.util.List;
import java.util.UUID;

public interface OrderService {

    List<OrderResponse> findAll(OrderFilterCriteria filterCriteria);

    OrderResponse findById(UUID orderId);

    OrderResponse create(OrderCreateRequest request);

    OrderResponse complete(UUID orderId);

    OrderResponse cancel(UUID orderId, OrderCancelRequest request);
}

