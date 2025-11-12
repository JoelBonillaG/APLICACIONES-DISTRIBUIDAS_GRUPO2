package com.event_driver_architecture_kafka.orders_service.controller;

import com.event_driver_architecture_kafka.orders_service.dto.ProductLocalResponse;
import com.event_driver_architecture_kafka.orders_service.service.ProductLocalService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products-local")
public class ProductLocalController {

    private final ProductLocalService productLocalService;

    @GetMapping
    public List<ProductLocalResponse> getAll() {
        return productLocalService.findAll();
    }

    @GetMapping("/{productId}")
    public ProductLocalResponse getById(@PathVariable UUID productId) {
        return productLocalService.findById(productId);
    }
}

