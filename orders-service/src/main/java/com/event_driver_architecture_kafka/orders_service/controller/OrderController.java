package com.event_driver_architecture_kafka.orders_service.controller;

import com.event_driver_architecture_kafka.orders_service.dto.OrderCancelRequest;
import com.event_driver_architecture_kafka.orders_service.dto.OrderCreateRequest;
import com.event_driver_architecture_kafka.orders_service.dto.OrderFilterCriteria;
import com.event_driver_architecture_kafka.orders_service.dto.OrderResponse;
import com.event_driver_architecture_kafka.orders_service.enums.OrderStatus;
import com.event_driver_architecture_kafka.orders_service.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public List<OrderResponse> getAllOrders(
            @RequestParam(value = "customerName", required = false) String customerName,
            @RequestParam(value = "status", required = false) OrderStatus status,
            @RequestParam(value = "createdFrom", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createdFrom,
            @RequestParam(value = "createdTo", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createdTo
    ) {
        OrderFilterCriteria criteria = new OrderFilterCriteria();
        criteria.setCustomerName(customerName);
        criteria.setStatus(status);
        criteria.setCreatedFrom(createdFrom);
        criteria.setCreatedTo(createdTo);
        return orderService.findAll(criteria);
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrderById(@PathVariable UUID orderId) {
        return orderService.findById(orderId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(@RequestBody @Valid OrderCreateRequest request) {
        return orderService.create(request);
    }

    @PutMapping("/{orderId}/complete")
    public OrderResponse completeOrder(@PathVariable UUID orderId) {
        return orderService.complete(orderId);
    }

    @PutMapping("/{orderId}/cancel")
    public OrderResponse cancelOrder(@PathVariable UUID orderId,
                                     @RequestBody @Valid OrderCancelRequest request) {
        return orderService.cancel(orderId, request);
    }
}

