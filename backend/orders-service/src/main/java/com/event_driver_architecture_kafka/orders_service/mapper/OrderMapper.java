package com.event_driver_architecture_kafka.orders_service.mapper;

import com.event_driver_architecture_kafka.common_domain.events.dto.OrderCancelledDataDto;
import com.event_driver_architecture_kafka.common_domain.events.dto.OrderCompletedDataDto;
import com.event_driver_architecture_kafka.common_domain.events.dto.OrderCreatedDataDto;
import com.event_driver_architecture_kafka.common_domain.events.dto.OrderItemDto;
import com.event_driver_architecture_kafka.orders_service.dto.OrderItemResponse;
import com.event_driver_architecture_kafka.orders_service.dto.OrderResponse;
import com.event_driver_architecture_kafka.orders_service.entity.Order;
import com.event_driver_architecture_kafka.orders_service.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    OrderResponse toResponse(Order order);

    OrderItemResponse toItemResponse(OrderItem item);

    @Mapping(target = "orderId", source = "id")
    @Mapping(target = "items", source = "items")
    @Mapping(target = "totalAmount", expression = "java(order.getTotalAmount() != null ? order.getTotalAmount() : java.math.BigDecimal.ZERO)")
    OrderCreatedDataDto toOrderCreatedEvent(Order order);

    @Mapping(target = "orderId", source = "id")
    @Mapping(target = "items", source = "items")
    @Mapping(target = "totalAmount", expression = "java(order.getTotalAmount() != null ? order.getTotalAmount() : java.math.BigDecimal.ZERO)")
    OrderCompletedDataDto toOrderCompletedEvent(Order order);

    @Mapping(target = "orderId", source = "id")
    @Mapping(target = "items", source = "items")
    @Mapping(target = "reason", source = "cancellationReason")
    OrderCancelledDataDto toOrderCancelledEvent(Order order);

    OrderItemDto toOrderItemDto(OrderItem item);

    List<OrderItemDto> toOrderItemDtos(List<OrderItem> items);
}
