package com.event_driver_architecture_kafka.inventory_service.service;

import com.event_driver_architecture_kafka.inventory_service.dto.ProductFilterCriteria;
import com.event_driver_architecture_kafka.inventory_service.dto.ProductRequest;
import com.event_driver_architecture_kafka.inventory_service.dto.ProductResponse;
import com.event_driver_architecture_kafka.inventory_service.dto.ProductUpdateRequest;

import java.util.List;
import java.util.UUID;

public interface ProductService {

    List<ProductResponse> findAll(ProductFilterCriteria filterCriteria);

    ProductResponse findById(UUID id);

    ProductResponse create(ProductRequest request);

    ProductResponse update(UUID id, ProductUpdateRequest request);

    void delete(UUID id);
}

