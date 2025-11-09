package com.event_driver_architecture_kafka.orders_service.repository;

import com.event_driver_architecture_kafka.orders_service.entity.ProductLocal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProductLocalRepository extends JpaRepository<ProductLocal, UUID> {

    Optional<ProductLocal> findByIdAndActiveTrue(UUID id);
}

