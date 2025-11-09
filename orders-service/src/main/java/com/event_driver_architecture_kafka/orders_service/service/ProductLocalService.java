package com.event_driver_architecture_kafka.orders_service.service;

import com.event_driver_architecture_kafka.orders_service.dto.ProductLocalResponse;

import java.util.List;
import java.util.UUID;

public interface ProductLocalService {

    List<ProductLocalResponse> findAll();

    ProductLocalResponse findById(UUID productId);
}

