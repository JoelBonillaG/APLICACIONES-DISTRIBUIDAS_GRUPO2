package com.event_driver_architecture_kafka.orders_service.service;

import com.event_driver_architecture_kafka.orders_service.dto.ProductLocalResponse;
import com.event_driver_architecture_kafka.orders_service.exception.ResourceNotFoundException;
import com.event_driver_architecture_kafka.orders_service.mapper.ProductLocalMapper;
import com.event_driver_architecture_kafka.orders_service.repository.ProductLocalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductLocalServiceImpl implements ProductLocalService {

    private final ProductLocalRepository productLocalRepository;
    private final ProductLocalMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<ProductLocalResponse> findAll() {
        return productLocalRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductLocalResponse findById(UUID productId) {
        return productLocalRepository.findById(productId)
                .map(mapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("El producto solicitado no existe en la caché local."));
    }
}

